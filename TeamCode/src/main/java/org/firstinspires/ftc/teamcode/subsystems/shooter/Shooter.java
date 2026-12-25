package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.util.ShooterUtil;

public class Shooter {
    public final Flywheel flywheel;
    public final Hood hood;
    public final Turret turret;

    public enum Mode {TURRET_LOCKED, TURRET_ENABLED, SOTM}
    private Mode mode;

    public Shooter(HardwareMap hardwareMap) {
        flywheel = new Flywheel(hardwareMap);
        hood = new Hood(hardwareMap);
        turret = new Turret(hardwareMap);
        mode = Mode.TURRET_ENABLED;
    }

    public void update() {
        flywheel.update();
        turret.update();
    }

    public void stop() {
        flywheel.stop();
        turret.home();
        hood.home();
    }
    public void setTargets(Pose current, Pose target, double veloX, double veloY, double vOffset, double hOffset, double tOffset) {
        double distance = current.distance(target);
        double v = ShooterUtil.getTargetFlywheelVelocity(distance);
        double h = ShooterUtil.getHoodTargetPosition(distance);
        double t = Turret.HOME_ANGLE;

        switch (mode) {
            case TURRET_LOCKED:
                break;

            case TURRET_ENABLED:
                t = angleTo(current, target) + tOffset;
                break;

            case SOTM:
                Pose newTarget = ShooterUtil.SOTM_Target(current, target, veloX, veloY);
                distance = current.distance(newTarget);
                v = ShooterUtil.getTargetFlywheelVelocity(distance);
                h = ShooterUtil.getHoodTargetPosition(distance);
                t = angleTo(current, newTarget) + tOffset;
                break;
        }

        flywheel.setTargetVelocity(v + vOffset);
        hood.setPosition(h + hOffset);
        turret.setTargetAngle(t);
    }

    public void setManualTargets(Pose current, Pose target, double veloX, double veloY, double mV, double mH, double tOffset) {
        double t = Turret.HOME_ANGLE;
        switch (mode) {
            case TURRET_LOCKED:
                break;

            case TURRET_ENABLED:
                t = angleTo(current, target) + tOffset;
                break;

            case SOTM:
                Pose newTarget = ShooterUtil.SOTM_Target(current, target, veloX, veloY);
                t = angleTo(current, newTarget) + tOffset;
                break;
        }
        flywheel.setTargetVelocity(mV);
        hood.setPosition(mH);
        turret.setTargetAngle(t);
    }

    public void setManualTargets(double mV, double mH, double mT) {
        flywheel.setTargetVelocity(mV);
        hood.setPosition(mH);
        turret.setTargetAngle(mT);
    }

    private static double angleTo(Pose current, Pose target) {
        double field = Math.atan2(target.y() - current.y(), target.x() - current.x());
        return Math.toDegrees(field - current.heading());
    }

    public void setMode(Mode mode) { this.mode = mode; }

    public Mode getMode() { return mode; }

}
