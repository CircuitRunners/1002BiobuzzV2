package org.firstinspires.ftc.teamcode.testers;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Button;

import org.firstinspires.ftc.teamcode.subsystems.LockingMecanumDrive;
import org.firstinspires.ftc.teamcode.subsystems.LockingMecanumDrive.LMecDriveState;

@Configurable
@TeleOp(name = "LMec Tester", group = "Testers")
public class LMecTester extends TesterOpMode {
    public static LMecDriveState STATE = LMecDriveState.UNLOCKED;

    private LockingMecanumDrive drive;
    private Servo lockingServo;

    @Override
    protected void initTester() {
        STATE = LMecDriveState.UNLOCKED;

        drive = new LockingMecanumDrive(hardwareMap);
        lockingServo = hardwareMap.get(Servo.class, "lockingServo");

        addTunable("LOCK_POSITION", LockingMecanumDrive.class, 0.01, 0, 1, () -> LockingMecanumDrive.LOCK_POSITION, v -> LockingMecanumDrive.LOCK_POSITION = v);
        addTunable("UNLOCK_POSITION", LockingMecanumDrive.class, 0.01, 0, 1, () -> LockingMecanumDrive.UNLOCK_POSITION, v -> LockingMecanumDrive.UNLOCK_POSITION = v);
    }

    @Override
    protected void runTester() {
        if (pressed(Button.CROSS)) {
            STATE = STATE == LMecDriveState.LOCKED ? LMecDriveState.UNLOCKED : LMecDriveState.LOCKED;
            refreshPanels(LMecTester.class);
        }

        if (STATE == LMecDriveState.LOCKED) drive.lock(); else drive.unlock();

        drive.drive(pad.getLeftY(), pad.getLeftX(), pad.getRightX());
    }

    @Override
    protected void showTelemetry() {
        tele.addData("State", drive.getState());
        tele.addData("Lock servo commanded", lockingServo.getPosition(), 3);
    }

    @Override
    protected String controls() {
        return "Sticks drive (robot centric), Cross lock/unlock";
    }
}
