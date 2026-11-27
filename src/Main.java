import controller.Controller2D;
import view.Window;

public class Main {
    public static void main(String[] args) {
        Window window = new Window(1200, 900);

        new Controller2D(
                window.getPanel(),
                window.getToolbar()
        );
    }
}