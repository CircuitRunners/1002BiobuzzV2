package org.firstinspires.ftc.teamcode.testers;

import com.bylazar.configurables.PanelsConfigurables;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Button;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Trigger;

import org.firstinspires.ftc.teamcode.util.GlobalTelemetry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public abstract class TesterOpMode extends OpMode {
    private static class Tunable {
        final String name;
        final Class<?> owner;
        final double step, min, max;
        final DoubleSupplier getter;
        final DoubleConsumer setter;

        Tunable(String name, Class<?> owner, double step, double min, double max,
                DoubleSupplier getter, DoubleConsumer setter) {
            this.name = name;
            this.owner = owner;
            this.step = step;
            this.min = min;
            this.max = max;
            this.getter = getter;
            this.setter = setter;
        }
    }

    private final List<Tunable> tunables = new ArrayList<>();
    private int selected = 0;
    private double stepScale = 1.0;

    private static final double TRIGGER_THRESHOLD = 0.2;

    protected GamepadEx pad;
    protected GlobalTelemetry tele;

    protected abstract void initTester();

    protected abstract void runTester();

    protected abstract void showTelemetry();

    protected abstract String controls();

    @Override
    public final void init() {
        tele = new GlobalTelemetry(telemetry, false);
        pad = new GamepadEx(gamepad1);
        initTester();
        refreshPanels(getClass());
    }

    @Override
    public final void init_loop() {
        pad.readButtons();
        updateMenu();
        tele.addLine("Press START to enable outputs");
        showAll();
    }

    @Override
    public final void loop() {
        pad.readButtons();
        updateMenu();
        runTester();
        showAll();
    }

    protected void addTunable(String name, Class<?> owner, double step, double min, double max,
                              DoubleSupplier getter, DoubleConsumer setter) {
        tunables.add(new Tunable(name, owner, step, min, max, getter, setter));
    }

    protected boolean pressed(Button button) {
        return pad.wasJustPressed(button);
    }

    protected boolean held(Trigger trigger) {
        return pad.getTrigger(trigger) > TRIGGER_THRESHOLD;
    }

    protected void refreshPanels(Class<?> owner) {
        PanelsConfigurables.refreshClass(owner);
    }

    private void updateMenu() {
        if (tunables.isEmpty()) return;

        if (pressed(Button.DPAD_RIGHT)) selected = (selected + 1) % tunables.size();
        if (pressed(Button.DPAD_LEFT)) selected = (selected + tunables.size() - 1) % tunables.size();
        if (pressed(Button.LEFT_BUMPER)) stepScale = Math.max(stepScale / 10.0, 0.01);
        if (pressed(Button.RIGHT_BUMPER)) stepScale = Math.min(stepScale * 10.0, 100.0);

        int direction = 0;
        if (pressed(Button.DPAD_UP)) direction++;
        if (pressed(Button.DPAD_DOWN)) direction--;
        if (direction != 0) {
            Tunable t = tunables.get(selected);
            double value = t.getter.getAsDouble() + direction * t.step * stepScale;
            t.setter.accept(Range.clip(value, t.min, t.max));
            refreshPanels(t.owner);
        }
    }

    private void showAll() {
        showTelemetry();

        tele.header("Tuning");
        if (!tunables.isEmpty()) {
            Tunable t = tunables.get(selected);
            tele.addData("Selected", "%s (step %.7f)", t.name, t.step * stepScale);
        }
        for (Tunable t : tunables) {
            tele.addData(t.name, t.getter.getAsDouble(), 7);
        }

        tele.header("Controls");
        tele.addLine(controls());
        tele.addLine("D-pad L/R select, U/D adjust, L1/R1 change step");
        tele.showLoopTime();
        tele.update();
    }
}
