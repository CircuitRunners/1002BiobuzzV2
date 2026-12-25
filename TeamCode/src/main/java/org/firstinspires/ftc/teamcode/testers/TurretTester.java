package org.firstinspires.ftc.teamcode.testers;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys.Button;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.subsystems.shooter.Turret;

@Configurable
@TeleOp(name = "Turret Tester", group = "Testers")
public class TurretTester extends TesterOpMode {
    public enum Mode {OFF, RAW_POWER, POSITION}

    public static Mode MODE = Mode.OFF;
    public static double TARGET_DEG = 0.0;
    public static double NUDGE_DEG = 5.0;
    public static double RAW_POWER = 0.0;
    public static double STICK_SCALE = 0.3;

    private static final double STICK_DEADBAND = 0.15;

    private Turret turret;
    private AnalogInput absolute;
    private CRServo turretLeft, turretRight;
    private double minVoltage = Double.POSITIVE_INFINITY, maxVoltage = Double.NEGATIVE_INFINITY;

    @Override
    protected void initTester() {
        MODE = Mode.OFF;
        RAW_POWER = 0.0;

        turret = new Turret(hardwareMap);
        TARGET_DEG = turret.getHeadingDeg();
        absolute = hardwareMap.get(AnalogInput.class, "turretAbsolute");
        turretLeft = hardwareMap.get(CRServo.class, "turretLeft");
        turretRight = hardwareMap.get(CRServo.class, "turretRight");

        addTunable("TARGET_DEG", TurretTester.class, 5, -180, 180, () -> TARGET_DEG, v -> TARGET_DEG = v);
        addTunable("RAW_POWER", TurretTester.class, 0.01, -1, 1, () -> RAW_POWER, v -> RAW_POWER = v);
        addTunable("kS", Turret.class, 0.01, 0, 1, () -> Turret.kS, v -> Turret.kS = v);
        addTunable("kP", Turret.class, 0.001, 0, 1, () -> Turret.kP, v -> Turret.kP = v);
        addTunable("kD", Turret.class, 0.0001, 0, 1, () -> Turret.kD, v -> Turret.kD = v);
        addTunable("TOLERANCE_DEG", Turret.class, 0.1, 0, 20, () -> Turret.TOLERANCE_DEG, v -> Turret.TOLERANCE_DEG = v);
        addTunable("HOME_ANGLE", Turret.class, 5, -180, 180, () -> Turret.HOME_ANGLE, v -> Turret.HOME_ANGLE = v);
        addTunable("ZERO_OFFSET_DEG", Turret.class, 1, -360, 360, () -> Turret.ZERO_OFFSET_DEG, v -> Turret.ZERO_OFFSET_DEG = v);
        addTunable("ANALOG_MIN_V", Turret.class, 0.01, 0, 5, () -> Turret.ANALOG_MIN_V, v -> Turret.ANALOG_MIN_V = v);
        addTunable("ANALOG_MAX_V", Turret.class, 0.01, 0, 5, () -> Turret.ANALOG_MAX_V, v -> Turret.ANALOG_MAX_V = v);
    }

    @Override
    protected void runTester() {
        if (pressed(Button.SQUARE)) nudge(NUDGE_DEG);
        if (pressed(Button.CIRCLE)) nudge(-NUDGE_DEG);
        if (pressed(Button.TRIANGLE)) moveTo(Turret.HOME_ANGLE);

        double stick = -pad.getRightX();
        boolean stickMoved = Math.abs(stick) > STICK_DEADBAND;
        if (stickMoved && MODE != Mode.RAW_POWER) {
            RAW_POWER = 0.0;
            setMode(Mode.RAW_POWER);
        }
        if (pressed(Button.CROSS)) setMode(Mode.OFF);

        if (MODE == Mode.OFF) {
            if (pressed(Button.LEFT_STICK_BUTTON)) {
                Turret.ZERO_OFFSET_DEG = AngleUnit.normalizeDegrees(Turret.ZERO_OFFSET_DEG + turret.getAbsoluteDeg());
                refreshPanels(Turret.class);
                reseed();
            }
            if (pressed(Button.RIGHT_STICK_BUTTON)) reseed();
        }

        switch (MODE) {
            case OFF:
                turret.readEncoder();
                turret.setPower(0.0);
                break;
            case RAW_POWER:
                turret.readEncoder();
                turret.setPower(stickMoved ? stick * STICK_SCALE : RAW_POWER);
                break;
            case POSITION:
                turret.setTargetAngle(TARGET_DEG);
                turret.update();
                break;
        }
    }

    private void nudge(double degrees) {
        double from = MODE == Mode.POSITION ? TARGET_DEG : turret.getHeadingDeg();
        moveTo(from + degrees);
    }

    private void moveTo(double degrees) {
        TARGET_DEG = AngleUnit.normalizeDegrees(degrees);
        setMode(Mode.POSITION);
    }

    private void reseed() {
        turret.seed();
        TARGET_DEG = turret.getHeadingDeg();
        refreshPanels(TurretTester.class);
    }

    private void setMode(Mode mode) {
        MODE = mode;
        refreshPanels(TurretTester.class);
    }

    @Override
    protected void showTelemetry() {
        double voltage = absolute.getVoltage();
        minVoltage = Math.min(minVoltage, voltage);
        maxVoltage = Math.max(maxVoltage, voltage);

        tele.addData("Mode", MODE);
        tele.addData("Target", TARGET_DEG, 1);
        tele.addData("Heading", turret.getHeadingDeg(), 1);
        tele.addData("Error", AngleUnit.normalizeDegrees(TARGET_DEG - turret.getHeadingDeg()), 1);
        tele.addData("Velocity deg/s", turret.getVelocityDegPerSec(), 0);
        tele.addData("Continuous angle", turret.getAngleDeg(), 1);
        tele.addData("Absolute angle", turret.getAbsoluteDeg(), 1);
        tele.addData("Drift", turret.getDriftDeg(), 1);
        tele.addData("Left power", turretLeft.getPower(), 3);
        tele.addData("Right power", turretRight.getPower(), 3);
        tele.addData("Voltage", voltage, 3);
        tele.addData("Lowest voltage seen", minVoltage, 3);
        tele.addData("Highest voltage seen", maxVoltage, 3);
    }

    @Override
    protected String controls() {
        return "Square step left, Circle step right, Triangle home, Cross off, right stick manual. While off: L3 set forward here, R3 re-seed";
    }

    @Override
    public void stop() {
        if (turret != null) turret.setPower(0.0);
    }
}
