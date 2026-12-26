package commands;

import pipe.PipelineStage;
import pipe.PipelineUtils;

public class EchoComand implements Command {
  @Override
  public boolean execute(PipelineStage pipelineStage) {
    String options = pipelineStage.getOptions();
    if (options != null) {
      String escapeOptions = ShellUtils.resolveQuotes(options);
      PipelineUtils.writeOutput(pipelineStage, escapeOptions);
    }

    return true;
  }
}
