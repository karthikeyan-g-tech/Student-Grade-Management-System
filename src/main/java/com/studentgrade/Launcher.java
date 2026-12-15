package com.studentgrade;

import com.studentgrade.ui.StudentGradeApp;

/**
 * Non-Application launcher class for environments running from the classpath.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        StudentGradeApp.main(args);
    }
}
