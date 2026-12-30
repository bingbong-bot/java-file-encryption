package com.filesecurity.ui;

/** Entry point for the packaged jar, which cannot start an Application subclass directly. */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        MainApplication.main(args);
    }
}
