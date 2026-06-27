module com.taller.pong {
    requires javafx.controls;
    requires javafx.graphics;

    exports com.taller.pong;
    exports com.taller.pong.infrastructure.javafx to javafx.graphics;
}
