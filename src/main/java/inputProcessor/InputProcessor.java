package inputProcessor;

import commands.StdErrFile;
import commands.StdOutFile;
import commands.UserInput;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import pipe.PipelineStage;

public class InputProcessor {

  public PipelineStage parsePipelineStage(String inputFromPipeline) {
    PipelineStage pipelineStage = new PipelineStage();
    pipelineStage.setStdin(System.in);
    pipelineStage.setStdout(System.out);
    pipelineStage.setStderr(System.err);
    RedirectionResult redirection = extractRedirectionInfo(inputFromPipeline);
    StdOutFile stdOutFile = redirection.stdOut();
    String outFile = removeQuotes(stdOutFile.stdOutFile());
    if (!outFile.isEmpty()) {
      try {
        FileOutputStream fos = new FileOutputStream(outFile, stdOutFile.append());
        pipelineStage.setStdout(fos);
        pipelineStage.setOutputRedirect(
            stdOutFile.append()
                ? ProcessBuilder.Redirect.appendTo(new File(outFile))
                : ProcessBuilder.Redirect.to(new File(outFile)));
      } catch (FileNotFoundException e) {
        e.printStackTrace();
      }
    }
    StdErrFile stdErrFile = redirection.stdErr();
      String stdedErrFile = removeQuotes(stdErrFile.stdErrFile());
      if (!stdedErrFile.isEmpty()) {
      try {
        FileOutputStream fos = new FileOutputStream(stdedErrFile, stdErrFile.append());
        pipelineStage.setStderr(fos);
        pipelineStage.setErrorRedirect(
            stdErrFile.append()
                ? ProcessBuilder.Redirect.appendTo(new File(stdedErrFile))
                : ProcessBuilder.Redirect.to(new File(stdedErrFile)));
      } catch (FileNotFoundException e) {
        e.printStackTrace();
      }
    }
    CommandParts commandParts = parseCommandAndOptions(redirection.cleanedInput());
    pipelineStage.setCommand(commandParts.command());
    pipelineStage.setOptions(commandParts.options());
    return pipelineStage;
  }

  private static String removeQuotes(String file) {
    if (file.isBlank()) return "";
    if (file.startsWith("\"")) {
      file = file.substring(1);
    } else if (file.endsWith("\"")) {
      file = file.substring(0, file.length() - 1);
    }
    return file;
  }

  private static RedirectionResult extractRedirectionInfo(String input) {
    String stdOutFile = "", stdErrFile = "";
    boolean stdOutAppend = false, stdErrAppend = false;
    String cleanedInput = input;

    if (input.contains("2>>")) {
      String[] split = input.split("2>>");
      cleanedInput = split[0].trim();
      stdErrFile = split[1].trim();
      stdErrAppend = true;
    } else if (input.contains("2>")) {
      String[] split = input.split("2>");
      cleanedInput = split[0].trim();
      stdErrFile = split[1].trim();
    } else if (input.contains(">>") || input.contains("1>>")) {
      String[] split = input.split(">>|1>>");
      cleanedInput = split[0].trim();
      stdOutFile = split[1].trim();
      stdOutAppend = true;
    } else if (input.contains(">") || input.contains("1>")) {
      String[] split = input.split(">|1>");
      cleanedInput = split[0].trim();
      stdOutFile = split[1].trim();
    }

    return new RedirectionResult(
        cleanedInput,
        new StdOutFile(stdOutFile, stdOutAppend),
        new StdErrFile(stdErrFile, stdErrAppend));
  }


  public static CommandParts parseCommandAndOptions(String input) {
    String command = null;
    String options = null;

    if (input.startsWith("\"")) {
      String regex = "\"([^\"]*)\"";
      Matcher matcher = Pattern.compile(regex).matcher(input);
      boolean hasMatch = matcher.find();
      if (hasMatch) {
        // group 0 is excluding double quotes
        command = matcher.group(0);
        options = input.substring(matcher.end()).trim();
      }
    } else if (input.startsWith("'")) {
      String regex = "'([^']*)'"; // '([^']*?)'
      Matcher matcher = Pattern.compile(regex).matcher(input);
      boolean hasMatch = matcher.find();
      if (hasMatch) {
        command = matcher.group(0);
        options = input.substring(matcher.end()).trim();
      }
    } else {
      command = input.split(" ")[0];
      if (command.equals(input)) {
        // let the option be null, null means user has not typed any option and still it is command
        // completion rather than file completion
      } else options = input.replaceFirst(Pattern.quote(command), "").trim();
    }
    return new CommandParts(command, options);
  }
}
