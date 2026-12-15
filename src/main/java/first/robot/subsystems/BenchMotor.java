package first.robot.subsystems;

import com.ctre.phoenix6.configs.CurrentLimitsConfigs;
import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.Slot1Configs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.NeutralOut;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.NeutralModeValue;
import first.robot.Constants.BenchMotorConstants;
import first.robot.Ports;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

/** One Kraken X44 on the bench. It can spin at a speed or move to a position. */
public class BenchMotor extends SubsystemBase {

    // ---- Hardware ----
    private final TalonFX motor = new TalonFX(Ports.BENCH_MOTOR, Ports.CAN_BUS);

    // ---- Control requests: "what we want the motor to do" ----
    // Speed in rotations per second, using the gains in slot 0.
    private final VelocityVoltage velocityRequest =
        new VelocityVoltage(0).withSlot(0);
    // Position in rotations, using Motion Magic and the gains in slot 1.
    private final MotionMagicVoltage positionRequest =
       new MotionMagicVoltage(0).withSlot(1);
    // Stop driving the motor.
    private final NeutralOut stopRequest = new NeutralOut();
// ---- Dashboard inputs (Tunables can be changed from Elastic) ----
private final TunableDouble dashboardRPM =
    Tunables.addDouble(
        "Bench Motor/Dashboard RPM", BenchMotorConstants.DEFAULT_DASHBOARD_RPM);
private final TunableDouble dashboardRotations =
    Tunables.addDouble("Bench Motor/Dashboard Rotations", 0.0);

/** Runs once, when the robot code starts. Sets up the motor. */
public BenchMotor() {
    TalonFXConfiguration config =
        new TalonFXConfiguration()
            .withMotorOutput(
                new MotorOutputConfigs()
                    .withInverted(BenchMotorConstants.INVERTED)
                    .withNeutralMode(NeutralModeValue.Brake))
            .withCurrentLimits(
                new CurrentLimitsConfigs()
                    .withStatorCurrentLimit(
                        BenchMotorConstants.STATOR_CURRENT_LIMIT_AMPS)
                    .withStatorCurrentLimitEnable(true)
                    .withSupplyCurrentLimit(
                        BenchMotorConstants.SUPPLY_CURRENT_LIMIT_AMPS)
                    .withSupplyCurrentLimitEnable(true))
            .withSlot0(
                new Slot0Configs()
                    .withKP(BenchMotorConstants.VELOCITY_KP)
                    .withKI(0)
                    .withKD(0)
                    .withKV(BenchMotorConstants.VELOCITY_KV))
            .withSlot1(
                new Slot1Configs()
                    .withKP(BenchMotorConstants.POSITION_KP)
                    .withKI(0)
                    .withKD(BenchMotorConstants.POSITION_KD)
                    .withKV(BenchMotorConstants.POSITION_KV))
            .withMotionMagic(
                new MotionMagicConfigs()
                    .withMotionMagicCruiseVelocity(
                        BenchMotorConstants.CRUISE_VELOCITY_RPS)
                    .withMotionMagicAcceleration(
                        BenchMotorConstants.ACCELERATION_RPS_PER_SEC));

motor.getConfigurator().apply(config);
motor.setPosition(0); // call wherever the shaft is right now "zero"
    
}

// =====================================================================
// Methods: small actions the commands below are built from
// =====================================================================

/** Spin at a speed in RPM. Phoenix wants rotations per second: divide by 60. */
public void setRPM(double rpm) {
    double max = BenchMotorConstants.MAX_RPM;
    double safeRPM = Math.clamp(rpm, -max, max); // never faster than MAX_RPM
    motor.setControl(velocityRequest.withVelocity(safeRPM / 60.0));
}

/** Move to a position, measured in motor rotations from zero. */
public void setRotations(double rotations) {
    double max = BenchMotorConstants.MAX_ROTATIONS;
    double safeRotations = Math.clamp(rotations, -max, max);
    motor.setControl(positionRequest.withPosition(safeRotations));
}

/** Stop driving the motor. Brake mode makes it resist turning. */
public void stop() {
    motor.setControl(stopRequest);
}

/** Call the current shaft position "zero". */
public void zeroPosition() {
    motor.setPosition(0);
}

public double getRPM() {
    return motor.getVelocity().getValueAsDouble() * 60.0;
}

public double getRotations() {
    return motor.getPosition().getValueAsDouble();
}
/** True when the motor is within tolerance of the last position we asked for. */
public boolean atPosition() {
    return Math.abs(getRotations() - positionRequest.Position)
        < BenchMotorConstants.POSITION_TOLERANCE_ROTATIONS;
}


// =====================================================================
// periodic() runs every 20 ms. We use it to send numbers to the dashboard.
// =====================================================================
@Override
public void periodic() {
    Telemetry.log("Bench Motor/Velocity RPM", getRPM());
    Telemetry.log("Bench Motor/Position Rotations", getRotations());
    Telemetry.log("Bench Motor/Target Rotations", positionRequest.Position);
    Telemetry.log("Bench Motor/At Position", atPosition());
    Telemetry.log("Bench Motor/Stator Current Amps",
        motor.getStatorCurrent().getValueAsDouble());
    Telemetry.log(
        "Bench Motor/Command",
        getCurrentCommand() != null ? getCurrentCommand().getName() : "none");
}


/** While held: spin at a fixed RPM. When released: stop. */
public Command runAtRPMCommand(double rpm) {
    return runEnd(() -> setRPM(rpm), this::stop).withName("Run At " + rpm + " RPM");
}
}