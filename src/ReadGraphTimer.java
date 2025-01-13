class ReadGraphTimer {
    public boolean isRunning;
    public long TIME_LIMIT = 30;
    public long secondsElapsed;
    private long startTime;

    public ReadGraphTimer() {
        this.isRunning = false;
        this.secondsElapsed = 0;
    }

    public void start() {
        this.isRunning = true;
        this.startTime = System.currentTimeMillis();
    }

    public void stop() {
        this.isRunning = false;
        this.secondsElapsed = (System.currentTimeMillis() - this.startTime) / 1000;
    }
}