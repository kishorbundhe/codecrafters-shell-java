package commands;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import pipe.PipelineStage;

public class ExternalCommandExecutor implements Command {

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    ProcessBuilder pb = build(pipelineStage);
    executeNonPipeBasedCommand(pb);
    return true;
  }

  public void execute(List<PipelineStage> pipelineStages) {
    List<ProcessBuilder> processBuilders = new ArrayList<>();
    for (PipelineStage pipelineStage : pipelineStages) {
      processBuilders.add(build(pipelineStage));
    }
    executePipeBasedCommand(processBuilders);
  }

  public ProcessBuilder build(PipelineStage pipelineStage) {
    List<String> args = prepareArguments(pipelineStage.getCommand(), pipelineStage.getOptions());
    ProcessBuilder pb = new ProcessBuilder(args);
    // Default to inheriting IO unless redirected
    pb.inheritIO();

    // Handle redirections from Main.java (Piping)
    if (pipelineStage.getInputRedirect() != null) {
      pb.redirectInput(pipelineStage.getInputRedirect());
    }
    // Handle explicit user-defined redirections (e.g. > or 2>)
    if (pipelineStage.getOutputRedirect() != null) {
      pb.redirectOutput(pipelineStage.getOutputRedirect());
    }
    // Handle explicit user-defined redirections for error
    if (pipelineStage.getErrorRedirect() != null) {
      pb.redirectError(pipelineStage.getErrorRedirect());
    }
    return pb;
  }

  private static void executeNonPipeBasedCommand(ProcessBuilder processBuilder) {
    try {
      Process process = processBuilder.start();
      process.waitFor();
    } catch (IOException | InterruptedException e) {
      e.printStackTrace();
    }
  }

  private static void executePipeBasedCommand(List<ProcessBuilder> processBuilders) {
    processBuilders.getLast().redirectOutput(ProcessBuilder.Redirect.INHERIT);
    try {
      List<Process> processes = ProcessBuilder.startPipeline(processBuilders);
      for (Process process : processes) {
        process.waitFor();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public List<String> prepareArguments(String command, String options) {
    List<String> args = new ArrayList<>();
    args.add(command.trim());

    if (options != null && !options.isBlank()) {
      List<String> tokenize = ShellUtils.resolveQuotesWithoutRegex(options);
      for (String token : tokenize) {
        if (token.equals(" ")) {
          continue;
        }
        args.add(token);
      }
    }
    return args;
  }
}
