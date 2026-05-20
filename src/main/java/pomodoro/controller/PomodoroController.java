package pomodoro.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import pomodoro.PomodoroTimer;
import pomodoro.model.TimerStateDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/timer")
public class PomodoroController {

    private final PomodoroTimer timer;
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public PomodoroController(PomodoroTimer timer) {
        this.timer = timer;
        timer.addListener(this::broadcastState);
    }

    // ---- REST 动作端点 ----

    @PostMapping("/start")
    public Map<String, Object> start() {
        timer.start();
        return Map.of("ok", true);
    }

    @PostMapping("/pause")
    public Map<String, Object> pause() {
        timer.pause();
        return Map.of("ok", true);
    }

    @PostMapping("/reset")
    public Map<String, Object> reset() {
        timer.reset();
        return Map.of("ok", true);
    }

    @PostMapping("/skip")
    public Map<String, Object> skip() {
        timer.skipToNext();
        return Map.of("ok", true);
    }

    @GetMapping("/state")
    public TimerStateDTO getState() {
        return timer.getState();
    }

    // ---- SSE 实时推送 ----

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(0L); // 0 = no timeout
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        // 立即发送当前状态
        sendState(emitter);

        return emitter;
    }

    private void broadcastState() {
        emitters.forEach(this::sendState);
    }

    private void sendState(SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event()
                    .name("tick")
                    .data(timer.getState()));
        } catch (IOException e) {
            emitters.remove(emitter);
        }
    }
}
