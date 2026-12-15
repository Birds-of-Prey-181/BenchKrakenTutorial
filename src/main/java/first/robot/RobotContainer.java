package first.robot;
import first.robot.Constants.BenchMotorConstants;
import first.robot.Constants.OperatorConstants;
import first.robot.subsystems.BenchMotor;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.button.CommandXboxController;
/** Builds the robot: makes the subsystems and connects buttons to commands. */
public class RobotContainer {
// ---- Subsystems ----
private final BenchMotor benchMotor = new BenchMotor();
// ---- Controllers ----
private final CommandXboxController driverController =
new CommandXboxController(OperatorConstants.DRIVER_CONTROLLER_PORT);
public RobotContainer() {
configureBindings();
}
/** The button map. One line per button. */
private void configureBindings() {
// Speed
// A (hold): spin at the fixed speed from Constants
driverController.a().whileTrue(
benchMotor.runAtRPMCommand(BenchMotorConstants.BUTTON_RPM));
}
/** No autonomous for the bench test. */
public Command getAutonomousCommand() {
return Commands.none();
  }
}  