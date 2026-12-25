package org.firstinspires.ftc.teamcode.subsystems;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Configurable
public class Intake {
    private final DcMotorEx intake, transfer;
    private final Servo blocker, ramp, pivot;
    private final DigitalChannel transferSensor, rampSensor;
    private final ElapsedTime rampTimer;
    public static double UNBLOCK_POSITION = 0.5, BLOCK_POSITION = 0.5;
    public static double RAMP_DOWN = 0.5, RAMP_UP = 0.5;
    public static double PIVOT_DOWN = 0.5, PIVOT_UP = 0.5;
    private boolean isFull = false;
    public static double HOLD_LIMIT_SECONDS = 0.5;
    public enum IntakeState {IDLE, INTAKING, OUTTAKING, TRANSFERING}
    private IntakeState state;
    private double currentIntakePower;
    private double targetIntakePower;
    private double currentTransferPower;
    private double targetTransferPower;
    public Intake(HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);

        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);

        blocker = hardwareMap.get(Servo.class, "blocker");
        pivot = hardwareMap.get(Servo.class, "pivot");

        ramp = hardwareMap.get(Servo.class, "flower");
        ramp.setDirection(Servo.Direction.REVERSE);
        rampUp();

        transferSensor = hardwareMap.get(DigitalChannel.class, "transferSensor");
        rampSensor = hardwareMap.get(DigitalChannel.class, "rampSensor");
        rampTimer = new ElapsedTime();

        state = IntakeState.IDLE;
    }

    public void update() {
        if (!rampHasBall()) {
            rampTimer.reset();
            isFull = false;
        }
        else if (rampTimer.seconds() >= HOLD_LIMIT_SECONDS) isFull = true;

        switch (state) {
            case IDLE:
                targetIntakePower = 0.0;
                targetTransferPower = 0.0;
                break;

            case INTAKING:
                targetIntakePower = 1.0;
                targetTransferPower = transferHasBall() ? 0.0 : 1.0;
                break;

            case OUTTAKING:
                targetIntakePower = -1.0;
                targetTransferPower = -1.0;
                break;

            case TRANSFERING:
                targetIntakePower = 1.0;
                targetTransferPower = 1.0;
                break;
        }

        if (currentIntakePower != targetIntakePower) {
            intake.setPower(targetIntakePower);
            currentIntakePower = targetIntakePower;
        }

        if (currentTransferPower != targetTransferPower) {
            transfer.setPower(targetTransferPower);
            currentTransferPower = targetTransferPower;
        }
    }
    public void stop() {
        state = IntakeState.IDLE;
        blockTransfer();
    }

    public void stopUnblocking() {
        state = IntakeState.IDLE;
        unblockTransfer();
    }
    public void intake() {
        state = IntakeState.INTAKING;
        blockTransfer();
    }
    public void outtake() {
        state = IntakeState.OUTTAKING;
        unblockTransfer();
    }
    public void transfer() {
        state = IntakeState.TRANSFERING;
        unblockTransfer();
    }
    public IntakeState getState() {
        return state;
    }
    public double getIntakeMotorVelocity() { return intake.getVelocity(); }
    public double getTransferMotorVelocity() { return transfer.getVelocity(); }
    public void blockTransfer() {
        blocker.setPosition(BLOCK_POSITION);
    }
    public void unblockTransfer() {
        blocker.setPosition(UNBLOCK_POSITION);
    }
    public void rampUp() { ramp.setPosition(RAMP_UP); }
    public void rampDown() { ramp.setPosition(RAMP_DOWN); }
    public void pivotUp() { pivot.setPosition(PIVOT_UP); }
    public void pivotDown() { pivot.setPosition(PIVOT_DOWN); }
    public boolean transferHasBall() { return transferSensor.getState(); }
    public boolean rampHasBall() { return rampSensor.getState(); }
    public boolean isFull() { return isFull; }
}
