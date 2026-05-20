package pomodoro;

import org.springframework.stereotype.Service;

import pomodoro.model.TimerStateDTO;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 番茄钟核心计时逻辑，基于状态机模式。
 * 作为 Spring 单例 Bean，整个应用共享一个计时器实例。
 */
@Service
public class PomodoroTimer {

    public enum State {
        WORK("工作中", 25 * 60),
        SHORT_BREAK("短休息", 5 * 60),
        LONG_BREAK("长休息", 15 * 60);

        public final String label;
        public final int totalSeconds;

        State(String label, int totalSeconds) {
            this.label = label;
            this.totalSeconds = totalSeconds;
        }
    }

    private static final int POMODOROS_BEFORE_LONG_BREAK = 4;

    private State state = State.WORK;
    private int remainingSeconds = State.WORK.totalSeconds;
    private int completedPomodoros = 0;
    private int workCountInCycle = 0;
    private volatile boolean running = false;

    private ScheduledExecutorService scheduler;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public synchronized void start() {
        if (running) return;
        running = true;
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::tick, 1, 1, TimeUnit.SECONDS);
        notifyListeners();
    }

    public synchronized void pause() {
        if (!running) return;
        running = false;
        shutdownScheduler();
        notifyListeners();
    }

    public synchronized void reset() {
        pause();
        remainingSeconds = state.totalSeconds;
        notifyListeners();
    }

    public synchronized void skipToNext() {
        pause();
        remainingSeconds = 0;
        transitionToNextState();
    }

    private void tick() {
        remainingSeconds--;
        notifyListeners();

        if (remainingSeconds <= 0) {
            transitionToNextState();
        }
    }

    private void transitionToNextState() {
        pause();

        if (state == State.WORK) {
            completedPomodoros++;
            workCountInCycle++;
            state = (workCountInCycle >= POMODOROS_BEFORE_LONG_BREAK)
                    ? State.LONG_BREAK : State.SHORT_BREAK;
        } else {
            if (state == State.LONG_BREAK) {
                workCountInCycle = 0;
            }
            state = State.WORK;
        }

        remainingSeconds = state.totalSeconds;
        notifyListeners();
    }

    private void shutdownScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public void removeListener(Runnable listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        listeners.forEach(Runnable::run);
    }

    public TimerStateDTO getState() {
        return new TimerStateDTO(state, remainingSeconds, completedPomodoros, running);
    }
}
