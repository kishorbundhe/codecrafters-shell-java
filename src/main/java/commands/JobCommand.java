package commands;

import java.util.*;

import pipe.PipelineStage;
import pipe.PipelineUtils;

public class JobCommand implements Command {

  private static final List<Process> processes = new LinkedList<>();
  private static final List<Long> pids = new LinkedList<>();
  private static final List<String> commandString = new LinkedList<>();

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    for (int i = 0; i < pids.size(); i++) {
      Integer jobIndex = getJobIndex(pids.get(i));
      String str = "[" + jobIndex + "]" + marker(i);
      String str1 = String.format("%-6s", str);
      final String status =
          processes.get(jobIndex - 1).isAlive() ? JobStatus.Running.name() : JobStatus.Done.name();
      String str2 = str1 + status;
      String str3 = String.format("%-24s", str2);
      String str4 = str3 + "" + getCommand(jobIndex, status);
      PipelineUtils.writeOutput(pipelineStage, str4);
    }

    return true;
  }

  private static String getCommand(Integer jobIndex, String status) {
    String str = commandString.get(jobIndex - 1);
    if (status.equalsIgnoreCase(JobStatus.Done.name())) {
      int lastIndexOf = str.lastIndexOf("&");
      removeJobs(jobIndex - 1);
      return str.substring(0, lastIndexOf);
    } else {
      return str;
    }
  }

  private static String marker(int i) {
    boolean secondLastElement = pids.size() - 2 == i;
    boolean lastElement = pids.size() - 1 == i;
    if (secondLastElement) {
      return "-";
    } else if (lastElement) {
      return "+";
    }
    return " ";
  }

  public void addJobs(long pid, Process p, String str) {
    processes.add(p);
    pids.add(pid);
    commandString.add(str);
  }

  public static void removeJobs(int index){
      processes.remove(index);
      pids.remove(index);
      commandString.remove(index);
  }

  public Integer getJobIndex(long pid) {
    return pids.indexOf(pid) + 1;
  }
}
