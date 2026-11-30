module com.olympus.quiz {
    requires javafx.controls;
    requires javafx.graphics;
    requires com.google.gson;
    requires java.desktop;

    opens com.olympus.quiz.model to com.google.gson;
    opens com.olympus.quiz.data to com.google.gson;
    opens com.olympus.quiz.audio;
    opens com.olympus.quiz.ui;

    exports com.olympus.quiz;
    exports com.olympus.quiz.model;
    exports com.olympus.quiz.data;
    exports com.olympus.quiz.audio;
    exports com.olympus.quiz.graphics;
    exports com.olympus.quiz.ui;
}
