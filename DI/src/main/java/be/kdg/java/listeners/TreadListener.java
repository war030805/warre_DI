package be.kdg.java.listeners;

public class TreadListener extends Thread {
    private Listener listener;
    public TreadListener(Listener listener) {
        this.listener = listener;
        super(listener);
    }

    public Listener getListener() {
        return listener;
    }

    @Override
    public void run() {
        listener.activate();
    }
}
