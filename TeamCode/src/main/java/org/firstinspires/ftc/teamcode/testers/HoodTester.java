package org.firstinspires.ftc.teamcode.testers;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Button;

import org.firstinspires.ftc.teamcode.subsystems.shooter.Hood;

@Configurable
@TeleOp(name = "Hood Tester", group = "Testers")
public class HoodTester extends TesterOpMode {
    public static double TARGET_POSITION = 0.0;
    public static double NUDGE = 0.01;
    public static boolean USE_LIMITS = false;

    private Hood hood;
    private Servo servo;

    @Override
    protected void initTester() {
        USE_LIMITS = false;
        TARGET_POSITION = Hood.HOME_POSITION;

        hood = new Hood(hardwareMap);
        servo = hardwareMap.get(Servo.class, "hood");

        addTunable("TARGET_POSITION", HoodTester.class, 0.01, 0, 1, () -> TARGET_POSITION, v -> TARGET_POSITION = v);
        addTunable("MIN_POSITION", Hood.class, 0.01, 0, 1, () -> Hood.MIN_POSITION, v -> Hood.MIN_POSITION = v);
        addTunable("MAX_POSITION", Hood.class, 0.01, 0, 1, () -> Hood.MAX_POSITION, v -> Hood.MAX_POSITION = v);
        addTunable("HOME_POSITION", Hood.class, 0.01, 0, 1, () -> Hood.HOME_POSITION, v -> Hood.HOME_POSITION = v);
    }

    @Override
    protected void runTester() {
        if (pressed(Button.TRIANGLE)) setTarget(TARGET_POSITION + NUDGE);
        if (pressed(Button.CROSS)) setTarget(TARGET_POSITION - NUDGE);
        if (pressed(Button.LEFT_STICK_BUTTON)) setTarget(Hood.HOME_POSITION);
        if (pressed(Button.SQUARE)) {
            Hood.MIN_POSITION = hood.getPosition();
            refreshPanels(Hood.class);
        }
        if (pressed(Button.CIRCLE)) {
            Hood.MAX_POSITION = hood.getPosition();
            refreshPanels(Hood.class);
        }
        if (pressed(Button.RIGHT_STICK_BUTTON)) {
            USE_LIMITS = !USE_LIMITS;
            refreshPanels(HoodTester.class);
        }

        if (USE_LIMITS) hood.setPosition(TARGET_POSITION);
        else servo.setPosition(TARGET_POSITION);
    }

    private void setTarget(double position) {
        TARGET_POSITION = Range.clip(position, 0.0, 1.0);
        refreshPanels(HoodTester.class);
    }

    @Override
    protected void showTelemetry() {
        tele.addData("Limits", USE_LIMITS ? "ON" : "OFF - watch for binding");
        tele.addData("Target", TARGET_POSITION, 3);
        tele.addData("Commanded", hood.getPosition(), 3);
        if (Hood.MIN_POSITION >= Hood.MAX_POSITION) tele.addLine("WARNING: MIN_POSITION must be below MAX_POSITION");
        if (Hood.HOME_POSITION < Hood.MIN_POSITION || Hood.HOME_POSITION > Hood.MAX_POSITION) {
            tele.addLine("WARNING: HOME_POSITION is outside the limits");
        }
    }

    @Override
    protected String controls() {
        return "Triangle up, Cross down, Square save as MIN, Circle save as MAX, L3 home, R3 limits on/off";
    }
}
