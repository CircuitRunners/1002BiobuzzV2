package org.firstinspires.ftc.teamcode.testers;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Button;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Trigger;

import org.firstinspires.ftc.teamcode.subsystems.Intake;

@Configurable
@TeleOp(name = "Intake Tester", group = "Testers")
public class IntakeTester extends TesterOpMode {
    public enum Command {STOP, STOP_UNBLOCKED, INTAKE, OUTTAKE, TRANSFER}

    public static Command COMMAND = Command.STOP;
    public static double NUDGE = 0.01;
    public static boolean RAMP_IS_UP = true;
    public static boolean PIVOT_IS_UP = true;

    private Intake intake;
    private Command active = Command.STOP;
    private Servo blocker, ramp, pivot;

    @Override
    protected void initTester() {
        COMMAND = Command.STOP;
        RAMP_IS_UP = true;
        PIVOT_IS_UP = true;

        intake = new Intake(hardwareMap);
        blocker = hardwareMap.get(Servo.class, "blocker");
        ramp = hardwareMap.get(Servo.class, "flower");
        pivot = hardwareMap.get(Servo.class, "pivot");

        addTunable("BLOCK_POSITION", Intake.class, 0.01, 0, 1, () -> Intake.BLOCK_POSITION, v -> Intake.BLOCK_POSITION = v);
        addTunable("UNBLOCK_POSITION", Intake.class, 0.01, 0, 1, () -> Intake.UNBLOCK_POSITION, v -> Intake.UNBLOCK_POSITION = v);
        addTunable("RAMP_UP", Intake.class, 0.01, 0, 1, () -> Intake.RAMP_UP, v -> Intake.RAMP_UP = v);
        addTunable("RAMP_DOWN", Intake.class, 0.01, 0, 1, () -> Intake.RAMP_DOWN, v -> Intake.RAMP_DOWN = v);
        addTunable("PIVOT_UP", Intake.class, 0.01, 0, 1, () -> Intake.PIVOT_UP, v -> Intake.PIVOT_UP = v);
        addTunable("PIVOT_DOWN", Intake.class, 0.01, 0, 1, () -> Intake.PIVOT_DOWN, v -> Intake.PIVOT_DOWN = v);
        addTunable("HOLD_LIMIT_SECONDS", Intake.class, 0.05, 0, 5, () -> Intake.HOLD_LIMIT_SECONDS, v -> Intake.HOLD_LIMIT_SECONDS = v);
    }

    @Override
    protected void runTester() {
        if (pressed(Button.TRIANGLE)) setRampUp(true);
        if (pressed(Button.CROSS)) setRampUp(false);
        if (pressed(Button.LEFT_STICK_BUTTON)) {
            COMMAND = COMMAND == Command.STOP ? Command.STOP_UNBLOCKED : Command.STOP;
            refreshPanels(IntakeTester.class);
        }
        if (pressed(Button.RIGHT_STICK_BUTTON)) {
            PIVOT_IS_UP = !PIVOT_IS_UP;
            refreshPanels(IntakeTester.class);
        }

        if (held(Trigger.RIGHT_TRIGGER)) active = Command.TRANSFER;
        else if (held(Trigger.LEFT_TRIGGER)) active = Command.INTAKE;
        else if (pad.isDown(Button.SHARE)) active = Command.OUTTAKE;
        else active = COMMAND;

        if (pressed(Button.CIRCLE)) nudgeBlocker(NUDGE);
        if (pressed(Button.SQUARE)) nudgeBlocker(-NUDGE);

        switch (active) {
            case STOP: intake.stop(); break;
            case STOP_UNBLOCKED: intake.stopUnblocking(); break;
            case INTAKE: intake.intake(); break;
            case OUTTAKE: intake.outtake(); break;
            case TRANSFER: intake.transfer(); break;
        }
        if (RAMP_IS_UP) intake.rampUp(); else intake.rampDown();
        if (PIVOT_IS_UP) intake.pivotUp(); else intake.pivotDown();
        intake.update();
    }

    private boolean isBlocking() {
        return active == Command.STOP || active == Command.INTAKE;
    }

    private void nudgeBlocker(double amount) {
        if (isBlocking()) Intake.BLOCK_POSITION = Range.clip(Intake.BLOCK_POSITION + amount, 0.0, 1.0);
        else Intake.UNBLOCK_POSITION = Range.clip(Intake.UNBLOCK_POSITION + amount, 0.0, 1.0);
        refreshPanels(Intake.class);
    }

    private void setRampUp(boolean up) {
        RAMP_IS_UP = up;
        refreshPanels(IntakeTester.class);
    }

    @Override
    protected void showTelemetry() {
        tele.addData("Command", active);
        tele.addData("State", intake.getState());
        tele.addData("Transfer has ball", intake.transferHasBall());
        tele.addData("Ramp has ball", intake.rampHasBall());
        tele.addData("Is full", intake.isFull());
        tele.addData("Intake velocity", intake.getIntakeMotorVelocity(), 0);
        tele.addData("Transfer velocity", intake.getTransferMotorVelocity(), 0);
        tele.addData("Blocker target", isBlocking() ? "BLOCK_POSITION" : "UNBLOCK_POSITION");
        tele.addData("Ramp target", RAMP_IS_UP ? "UP" : "DOWN");
        tele.addData("Pivot target", PIVOT_IS_UP ? "UP" : "DOWN");
        tele.addData("Blocker commanded", blocker.getPosition(), 3);
        tele.addData("Ramp commanded", ramp.getPosition(), 3);
        tele.addData("Pivot commanded", pivot.getPosition(), 3);
    }

    @Override
    protected String controls() {
        return "Hold L2 intake, R2 transfer, Share outtake. Square/Circle blocker -/+, L3 block/unblock, Triangle ramp up, Cross ramp down, R3 pivot";
    }
}
