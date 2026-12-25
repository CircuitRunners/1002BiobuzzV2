package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

@Configurable
public class Flywheel {
    private final DcMotorEx leftWheel, rightWheel;
    public static double lS = 0.0, lV = 0.0, lP = 0.0;
    public static double rS = 0.0, rV = 0.0, rP = 0.0;
    public static double BB_THRESHOLD = 100.0;
    private double targetVelocity = 0.0;
    public Flywheel(HardwareMap hardwareMap) {
        leftWheel = hardwareMap.get(DcMotorEx.class, "leftWheel");
        leftWheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        leftWheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        rightWheel = hardwareMap.get(DcMotorEx.class, "rightWheel");
        rightWheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightWheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void update() {
        double leftError = targetVelocity - leftWheel.getVelocity();
        double leftOutput = lS + (lV * targetVelocity) + (lP * leftError);
        if (targetVelocity <= 0) leftOutput = 0.0;
        else if (leftError >= BB_THRESHOLD) leftOutput = 1.0;
        else if (-leftError >= BB_THRESHOLD) leftOutput = -0.1;
        leftOutput = Range.clip(leftOutput, -1.0, 1.0);
        leftWheel.setPower(leftOutput);

        double rightError = targetVelocity - rightWheel.getVelocity();
        double rightOutput = rS + (rV * targetVelocity) + (rP * rightError);
        if (targetVelocity <= 0) rightOutput = 0.0;
        else if (rightError >= BB_THRESHOLD) rightOutput = 1.0;
        else if (-rightError >= BB_THRESHOLD) rightOutput = -0.1;
        rightOutput = Range.clip(rightOutput, -1.0, 1.0);
        rightWheel.setPower(rightOutput);
    }

    public void stop() {
        targetVelocity = 0.0;
        leftWheel.setPower(0.0);
        rightWheel.setPower(0.0);
    }

    public void setPower(double leftPower, double rightPower) {
        leftWheel.setPower(leftPower);
        rightWheel.setPower(rightPower);
    }

    public void setTargetVelocity(double target) {
        targetVelocity = target;
    }

    public double getTargetVelocity() {
        return targetVelocity;
    }

    public double getVelocity() {
        return (leftWheel.getVelocity() + rightWheel.getVelocity()) / 2;
    }

    public double getLeftVelocity() {
        return leftWheel.getVelocity();
    }

    public double getRightVelocity() {
        return rightWheel.getVelocity();
    }

}