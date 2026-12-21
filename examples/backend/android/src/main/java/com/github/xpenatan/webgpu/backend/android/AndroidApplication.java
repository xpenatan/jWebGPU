package com.github.xpenatan.webgpu.backend.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.Display;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import com.github.xpenatan.webgpu.JWebGPUBackend;
import com.github.xpenatan.webgpu.JWebGPUAndroid;
import com.github.xpenatan.webgpu.JWebGPU;
import com.github.xpenatan.webgpu.WGPUAndroidWindow;
import com.github.xpenatan.webgpu.WGPUBackendType;
import com.github.xpenatan.webgpu.JWebGPULoader;
import com.github.xpenatan.webgpu.backend.core.ApplicationListener;
import com.github.xpenatan.webgpu.backend.core.WGPUApp;

public class AndroidApplication extends Activity implements Choreographer.FrameCallback {

    private volatile int wGPUInit;
    private WGPUApp wgpu;
    private ApplicationListener applicationListener;
    private Surface surface;
    private WGPUAndroidWindow androidWindow;
    private boolean errorDialogShown = false;
    private boolean frameCallbackPosted = false;
    private boolean listenerStarted;
    private boolean startupComplete;
    private JWebGPUBackend backend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupFullScreen();

        wgpu = createWGPUApp();

        backend = JWebGPUBackend.valueOf(BuildConfig.JWEBGPU_BACKEND);
        JWebGPULoader.init(backend, (isSuccess, e) -> {
            System.out.println("WebGPU Init Success: " + isSuccess);
            if(isSuccess) {
                wGPUInit = 1;
            }
            else {
                showErrorDialog(e);
            }
        });
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        frameCallbackPosted = false;

        try {
            if(surface != null) {
                if(wGPUInit == 3) {
                    if(wgpu.surface == null) {
                        // Re-create surface/config after lifecycle teardown.
                        wGPUInit = 2;
                    }
                }

                if(wGPUInit == 3) {
                    try {
                        applicationListener.render(wgpu);
                        wgpu.checkStartupErrors();
                        if(!startupComplete) {
                            wgpu.startupComplete();
                            startupComplete = true;
                            System.out.println("WGPU first frame: " + wgpu.backendType());
                        }
                    } catch(RuntimeException error) {
                        if(startupComplete) throw error;
                        retryStartup(error);
                    }
                }
                else if(wGPUInit > 0) {
                    if(wGPUInit == 1) {
                        wGPUInit = 2;
                        androidWindow = new JWebGPU().createWGPUAndroidWindow();
                        androidWindow.initLogcat();
                        JWebGPUAndroid.setSurface(androidWindow, surface);
                        WindowManager windowManager = (WindowManager)getApplicationContext().getSystemService(WINDOW_SERVICE);
                        Display display = windowManager.getDefaultDisplay();
                        wgpu.width = display.getWidth();
                        wgpu.height = display.getHeight();
                        if(backend == JWebGPUBackend.WGPU) wgpu.init(startupBackends());
                        else wgpu.init();
                    }
                    else if(wGPUInit == 2 && wgpu.isReady()) {
                        try {
                            wgpu.beginSurfaceStartup();
                            createSurface();
                            listenerStarted = true;
                            applicationListener.create(wgpu);
                            wgpu.checkStartupErrors();
                            wGPUInit = 3;
                        } catch(RuntimeException error) {
                            retryStartup(error);
                        }
                    }
                }
                wgpu.update();
            }
            if(shouldRunFrames()) {
                postFrameCallbackIfNeeded();
            }

        } catch(Throwable e) {
            if(!startupComplete && listenerStarted && e instanceof RuntimeException) {
                retryStartup((RuntimeException)e);
                postFrameCallbackIfNeeded();
                return;
            }
            e.printStackTrace();
            showErrorDialog(e);
            removeFrameCallbackIfNeeded();
        }
    }

    protected WGPUApp createWGPUApp() { return new WGPUApp(); }

    /** Reported initialization errors retry with a fresh instance; native process crashes cannot retry here. */
    protected WGPUBackendType[] startupBackends() {
        return new WGPUBackendType[]{WGPUBackendType.Vulkan, WGPUBackendType.OpenGLES};
    }

    private void retryStartup(RuntimeException error) {
        if(listenerStarted) {
            listenerStarted = false;
            applicationListener.dispose();
        }
        wgpu.failStartup(error.getMessage());
        wGPUInit = 2;
    }

    @Override
    protected void onPause() {
        super.onPause();
        removeFrameCallbackIfNeeded();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(shouldRunFrames()) postFrameCallbackIfNeeded();
    }

    @Override
    protected void onDestroy() {
        removeFrameCallbackIfNeeded();
        disposeCurrentSession();
        super.onDestroy();
    }

    protected void initialize(ApplicationListener applicationListener) {
        SurfaceView surfaceView = new SurfaceView(this);
        initialize(applicationListener, surfaceView, surfaceView);
    }

    protected void initialize(ApplicationListener applicationListener, SurfaceView surfaceView, View root) {
        this.applicationListener = applicationListener;
        setupSurface(surfaceView);
        setContentView(root);
    }

    private void createSurface() {
        wgpu.surface = wgpu.api.createWGPUSurface();
        if(!wgpu.instance.createAndroidSurface(androidWindow, wgpu.surface)) {
            wgpu.surface.dispose();
            wgpu.surface = null;
            throw new IllegalStateException("Cannot create Android surface");
        }
    }

    private void setupFullScreen() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        // Enable immersive fullscreen
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        );
        decorView.setOnApplyWindowInsetsListener((v, insets) -> {
            // Remove insets so content goes edge-to-edge
            return insets.consumeSystemWindowInsets();
        });

        // Allow drawing into the display cutout area (notch/hole-punch) for API 28+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
    }

    private void setupSurface(SurfaceView surfaceView) {
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {

            @Override
            public void surfaceCreated(SurfaceHolder holder) {
                surface = holder.getSurface();
                postFrameCallbackIfNeeded();
            }

            @Override
            public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            }

            @Override
            public void surfaceDestroyed(SurfaceHolder holder) {
                removeFrameCallbackIfNeeded();
                disposeCurrentSession();
                surface = null;
            }
        });
    }

    private boolean shouldRunFrames() {
        return !isFinishing() && !isDestroyed() && surface != null;
    }

    private void postFrameCallbackIfNeeded() {
        if(frameCallbackPosted) {
            return;
        }
        frameCallbackPosted = true;
        Choreographer.getInstance().postFrameCallback(this);
    }

    private void removeFrameCallbackIfNeeded() {
        if(!frameCallbackPosted) {
            return;
        }
        Choreographer.getInstance().removeFrameCallback(this);
        frameCallbackPosted = false;
    }

    private void disposeCurrentSession() {
        if(listenerStarted && applicationListener != null) {
            listenerStarted = false;
            applicationListener.dispose();
        }
        if(wgpu != null) wgpu.dispose();
        if(androidWindow != null) {
            JWebGPUAndroid.setSurface(androidWindow, null);
            androidWindow.dispose();
            androidWindow = null;
        }
        startupComplete = false;
        if(wGPUInit > 0) wGPUInit = 1;
    }

    private void showErrorDialog(Throwable e) {
        if(errorDialogShown) {
            return;
        }
        errorDialogShown = true;
        runOnUiThread(() -> {
            if(isFinishing()) {
                return;
            }
            String errorMessage = e.getClass().getSimpleName();
            if(e.getMessage() != null && !e.getMessage().isEmpty()) {
                errorMessage += "\n" + e.getMessage();
            }
            new AlertDialog.Builder(AndroidApplication.this)
                    .setTitle("WebGPU Error")
                    .setMessage(errorMessage)
                    .setCancelable(false)
                    .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }
}
