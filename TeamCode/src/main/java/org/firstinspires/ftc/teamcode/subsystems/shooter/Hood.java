package org.firstinspires.ftc.teamcode.subsystems.shooter;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@Configurable
public class Hood {
    private final Servo hood;
    public static final double MIN_POSITION = 0.5, MAX_POSITION = 0.5;
    private static final double HOME_POSITION = 0.0;

    public Hood(HardwareMap hardwareMap) {
        hood = hardwareMap.get(Servo.class, "hood");
        hood.setDirection(Servo.Direction.REVERSE);
        hood.setPosition(HOME_POSITION);
    }

    public void home() { hood.setPosition(HOME_POSITION); }

    public void setPosition(double position) {
        hood.setPosition(Range.clip(position, MIN_POSITION, MAX_POSITION));
    }

    public double getPosition() { return hood.getPosition(); }

}