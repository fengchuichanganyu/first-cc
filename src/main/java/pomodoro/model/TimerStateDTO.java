package pomodoro.model;

import pomodoro.PomodoroTimer;

/**
 * 暴露给前端的计时器状态快照（不可变 DTO）。
 */
public class TimerStateDTO {

    private final String state;
    private final String stateLabel;
    private final int remainingSeconds;
    private final int totalSeconds;
    private final int completedPomodoros;
    private final boolean running;

    public TimerStateDTO(PomodoroTimer.State state, int remainingSeconds, int completedPomodoros, boolean running) {
        this.state = state.name();
        this.stateLabel = state.label;
        this.remainingSeconds = remainingSeconds;
        this.totalSeconds = state.totalSeconds;
        this.completedPomodoros = completedPomodoros;
        this.running = running;
    }

    public String getState() { return state; }
    public String getStateLabel() { return stateLabel; }
    public int getRemainingSeconds() { return remainingSeconds; }
    public int getTotalSeconds() { return totalSeconds; }
    public int getCompletedPomodoros() { return completedPomodoros; }
    public boolean isRunning() { return running; }
}
