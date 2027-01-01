package commands;

import java.util.HashMap;
import java.util.Map;
import pipe.PipelineStage;
import pipe.PipelineUtils;

public class CompleteCommand implements Command {

  private Map<String, String> commandSpecificationMap = new HashMap<>();

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    String command = "";
    if (pipelineStage.getOptions().contains("-p")) {
      command = pipelineStage.getOptions().replace("-p", "").trim();
      print(pipelineStage, command);
    } else if (pipelineStage.getOptions().contains("-C")) {
      command = pipelineStage.getOptions().replace("-C", "").trim();
      registerCommand(command);
    }
    return true;
  }

  private void print(PipelineStage pipelineStage, String command) {
    String script = commandSpecificationMap.get(command);
    if (script == null) {
      PipelineUtils.writeOutput(
          pipelineStage, "complete: " + command + ": no completion specification");
    } else {
      PipelineUtils.writeOutput(pipelineStage, "complete: -C \'" + script + "\' " + command);
    }
  }

  private void registerCommand(String command) {
    String[] split = command.split("\\s+");
    String script = split[0].trim();
    command = split[1].trim();
    commandSpecificationMap.put(command, script);
  }
}
