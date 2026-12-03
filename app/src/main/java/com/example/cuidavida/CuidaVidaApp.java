package com.example.cuidavida;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.os.Bundle;

import androidx.core.view.WindowInsetsControllerCompat;

public class CuidaVidaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        registerActivityLifecycleCallbacks(
                new ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(
                    Activity activity,
                    Bundle savedInstanceState) {

                configurarBarraStatus(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                configurarBarraStatus(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityPaused(Activity activity) {}

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(
                    Activity activity,
                    Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {}
        });
    }

    private void configurarBarraStatus(Activity activity) {

        // Cor de fundo para versões que permitem personalização.
        activity.getWindow().setStatusBarColor(
                Color.rgb(255, 245, 242)
        );

        // Solicita ícones escuros na barra de status.
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(
                        activity.getWindow(),
                        activity.getWindow().getDecorView()
                );

        controller.setAppearanceLightStatusBars(true);
    }
}