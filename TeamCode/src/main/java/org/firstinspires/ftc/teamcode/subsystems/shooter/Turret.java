package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.hardware.digitalchickenlabs.OctoQuad;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Configurable
public class Turret {
    private static final double TICKS_PER_REV = 1024 * 4;
    private static final int CHANNEL = 2;
    private static final int VEL_INTERVAL_MS = 25;

    public static double ANALOG_MIN_V = 0.0, ANALOG_MAX_V = 3.2;
    public static double ZERO_OFFSET_DEG = 0.0, HOME_ANGLE = 0.0;
    private final AnalogInput absolute;
    private final OctoQuad octoquad;
    private final OctoQuad.EncoderDataBlock data = new OctoQuad.EncoderDataBlock();

    private int seedTicks;
    private double seedDeg, angleDeg, targetAngleDeg, velocityDegPerSec;

    private final CRServo turretLeft, turretRight;
    public static double kP = 0.0, kD = 0.0, kS = 0.0;
    public static double TOLERANCE_DEG = 1.0;

    public Turret(HardwareMap hardwareMap) {
        absolute = hardwareMap.get(AnalogInput.class, "turretAbsolute");
        octoquad = hardwareMap.get(OctoQuad.class, "octoquad");
        octoquad.setChannelBankConfig(OctoQuad.ChannelBankConfig.ALL_QUADRATURE);
        octoquad.setSingleVelocitySampleInterval(CHANNEL, VEL_INTERVAL_MS);
        seed();
        home();

        turretLeft = hardwareMap.get(CRServo.class, "turretLeft");
        turretLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        turretRight = hardwareMap.get(CRServo.class, "turretRight");
        turretRight.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void seed() {
        double sin = 0, cos = 0;
        for (int i = 0; i < 20; i++) {
            double rad = Math.toRadians(getAbsoluteDeg());
            sin += Math.sin(rad);
            cos += Math.cos(rad);
        }
        seedDeg = Math.toDegrees(Math.atan2(sin, cos));
        for (int i = 0; i < 5; i++) {
            octoquad.readAllEncoderData(data);
            if (data.isDataValid()) {
                seedTicks = data.positions[CHANNEL];
                readEncoder();
                return;
            }
        }
        throw new IllegalStateException("Turret: no valid OctoQuad data");
    }

    private boolean readEncoder() {
        octoquad.readAllEncoderData(data);
        if (!data.isDataValid()) return false;
        angleDeg = seedDeg + (data.positions[CHANNEL] - seedTicks) * 360.0 / TICKS_PER_REV;
        velocityDegPerSec = data.velocities[CHANNEL] * (1000.0 / VEL_INTERVAL_MS) * 360.0 / TICKS_PER_REV;
        return true;
    }

    public void update() {
        if (!readEncoder()) {
            setPower(0.0);
            return;
        }
        double error = getErrorDeg();
        double output = kP * error - kD * velocityDegPerSec;
        if (Math.abs(error) > TOLERANCE_DEG) output += kS * Math.signum(error);
        setPower(output);
    }

    public void home() {
        setTargetAngle(HOME_ANGLE);
    }

    public void setTargetAngle(double angle) {
        targetAngleDeg = angle;
    }

    public void setPower(double power) {
        turretLeft.setPower(power);
        turretRight.setPower(power);
    }

    public double getAbsoluteDeg() {
        double raw = (absolute.getVoltage() - ANALOG_MIN_V) / (ANALOG_MAX_V - ANALOG_MIN_V) * 360.0;
        return AngleUnit.normalizeDegrees(raw - ZERO_OFFSET_DEG);
    }

    public double getAngleDeg() { return angleDeg; }

    public double getHeadingDeg() { return AngleUnit.normalizeDegrees(angleDeg); }

    public double getVelocityDegPerSec() { return velocityDegPerSec; }

    public double getErrorDeg() {
        return AngleUnit.normalizeDegrees(targetAngleDeg - getHeadingDeg());
    }

    public double getDriftDeg() {
        return AngleUnit.normalizeDegrees(angleDeg - getAbsoluteDeg());
    }
}
