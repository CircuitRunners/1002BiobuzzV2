package org.firstinspires.ftc.teamcode.util;
import com.pedropathing.math.Pose;

public class ShooterUtil {
    public static double getHoodTargetPosition(double distance) {
        return getLUTValue(hoodLUT, distance);
    }
    public static double getTargetFlywheelVelocity(double distance) {
        return getLUTValue(veloLUT, distance);
    }
    public static double getTimeOfFlight(Pose current, Pose target) {
        return getLUTValue(tofLUT, current.distance(target));
    }
    public static Pose SOTM_Target(Pose current, Pose target, double veloX, double veloY) {
        double timeOfFlight = getTimeOfFlight(current, target);

        if (!Double.isFinite(timeOfFlight)) {
            timeOfFlight = 0.0;
        }

        double targetX = target.x();
        double targetY = target.y();

        for (int i = 0; i < 10; i++) {
            targetX = target.x() - timeOfFlight * veloX;
            targetY = target.y() - timeOfFlight * veloY;

            Pose newTarget = new Pose(targetX, targetY);

            timeOfFlight = getTimeOfFlight(current, newTarget);

            if (!Double.isFinite(timeOfFlight)) {
                timeOfFlight = 0.0;
            }
        }

        return new Pose(targetX, targetY);
    }
    public static double getLUTValue(double[][] lut, double input) {
        if (lut == null || lut.length == 0) {
            throw new IllegalArgumentException("Lookup table is empty");
        }

        if (input < lut[0][0]) {
            return lut[0][1];
        }

        if (input > lut[lut.length - 1][0]) {
            return lut[lut.length - 1][1];
        }

        for (int i = 0; i < lut.length - 1; i++) {
            double input0 = lut[i][0];
            double input1 = lut[i + 1][0];

            if (input <= input1 && input >= input0) {
                double value0 = lut[i][1];
                double value1 = lut[i + 1][1];

                if (input1 == input0) {
                    return value0;
                }

                double t = (input - input0) / (input1 - input0);

                return value0 + t * (value1 - value0);
            }
        }

        throw new IllegalStateException("Lookup Table misconfigured");
    }

    public static double[][] veloLUT = {
            {0.0, 0.0}
    };

    public static double[][] hoodLUT = {
            {0.0, 0.0}
    };

    public static double[][] tofLUT = {
            {0.0, 0.0}
    };
}