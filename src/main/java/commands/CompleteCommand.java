package commands;

import pipe.PipelineStage;
import pipe.PipelineUtils;

import java.util.HashMap;
import java.util.Map;

public class CompleteCommand implements Command {

  private Map<String, String> commandSpecificationMap = new HashMap<>();

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    String command = pipelineStage.getOptions().replace("-p", "").trim();
    if (pipelineStage.getOptions().contains("-p")) {
      print(pipelineStage, command);
    }
    return true;
  }

  private void print(PipelineStage pipelineStage, String command) {
    String script = commandSpecificationMap.get(command);
    if (script == null) {
      PipelineUtils.writeOutput(
          pipelineStage, "complete: " + command + ": no completion specification");
    }
  }

  private void registerCommand(String command, String script) {
    commandSpecificationMap.put(command, script);
  }
}
