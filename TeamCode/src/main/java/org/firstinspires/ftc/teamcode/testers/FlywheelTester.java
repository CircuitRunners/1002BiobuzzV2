package org.firstinspires.ftc.teamcode.testers;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Button;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Trigger;

import org.firstinspires.ftc.teamcode.subsystems.shooter.Flywheel;

@Configurable
@TeleOp(name = "Flywheel Tester", group = "Testers")
public class FlywheelTester extends TesterOpMode {
    public enum Mode {STOPPED, RAW_POWER, VELOCITY}

    public static Mode MODE = Mode.STOPPED;
    public static double TARGET_VELOCITY = 500.0;
    public static double LEFT_POWER = 0.1, RIGHT_POWER = 0.1;

    private Flywheel flywheel;
    private Mode active = Mode.STOPPED;
    private DcMotorEx leftWheel, rightWheel;

    @Override
    protected void initTester() {
        MODE = Mode.STOPPED;

        flywheel = new Flywheel(hardwareMap);
        leftWheel = hardwareMap.get(DcMotorEx.class, "leftWheel");
        rightWheel = hardwareMap.get(DcMotorEx.class, "rightWheel");

        addTunable("TARGET_VELOCITY", FlywheelTester.class, 50, 0, 10000, () -> TARGET_VELOCITY, v -> TARGET_VELOCITY = v);
        addTunable("LEFT_POWER", FlywheelTester.class, 0.05, -1, 1, () -> LEFT_POWER, v -> LEFT_POWER = v);
        addTunable("RIGHT_POWER", FlywheelTester.class, 0.05, -1, 1, () -> RIGHT_POWER, v -> RIGHT_POWER = v);
        addTunable("lS", Flywheel.class, 0.01, 0, 1, () -> Flywheel.lS, v -> Flywheel.lS = v);
        addTunable("lV", Flywheel.class, 0.00001, 0, 1, () -> Flywheel.lV, v -> Flywheel.lV = v);
        addTunable("lP", Flywheel.class, 0.0001, 0, 1, () -> Flywheel.lP, v -> Flywheel.lP = v);
        addTunable("rS", Flywheel.class, 0.01, 0, 1, () -> Flywheel.rS, v -> Flywheel.rS = v);
        addTunable("rV", Flywheel.class, 0.00001, 0, 1, () -> Flywheel.rV, v -> Flywheel.rV = v);
        addTunable("rP", Flywheel.class, 0.0001, 0, 1, () -> Flywheel.rP, v -> Flywheel.rP = v);
        addTunable("BB_THRESHOLD", Flywheel.class, 10, 0, 100000, () -> Flywheel.BB_THRESHOLD, v -> Flywheel.BB_THRESHOLD = v);
    }

    @Override
    protected void runTester() {
        if (pressed(Button.CROSS)) setMode(Mode.VELOCITY);
        if (pressed(Button.TRIANGLE)) setMode(Mode.RAW_POWER);
        if (pressed(Button.CIRCLE)) setMode(Mode.STOPPED);

        active = held(Trigger.RIGHT_TRIGGER) ? Mode.VELOCITY : MODE;
        switch (active) {
            case STOPPED:
                flywheel.stop();
                break;
            case RAW_POWER:
                flywheel.setPower(LEFT_POWER, RIGHT_POWER);
                break;
            case VELOCITY:
                flywheel.setTargetVelocity(TARGET_VELOCITY);
                flywheel.update();
                break;
        }
    }

    private void setMode(Mode mode) {
        MODE = mode;
        refreshPanels(FlywheelTester.class);
    }

    @Override
    protected void showTelemetry() {
        double target = active == Mode.VELOCITY ? TARGET_VELOCITY : 0.0;
        double left = flywheel.getLeftVelocity(), right = flywheel.getRightVelocity();
        tele.addData("Mode", active);
        tele.addData("Target", target, 0);
        tele.addData("Left velocity", left, 0);
        tele.addData("Right velocity", right, 0);
        tele.addData("Left error", target - left, 0);
        tele.addData("Right error", target - right, 0);
        tele.addData("Left power", leftWheel.getPower(), 3);
        tele.addData("Right power", rightWheel.getPower(), 3);
    }

    @Override
    protected String controls() {
        return "Hold R2 to spin up. Cross velocity control, Triangle raw power, Circle stop";
    }

    @Override
    public void stop() {
        if (flywheel != null) flywheel.stop();
    }
}
