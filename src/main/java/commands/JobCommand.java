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
    for (long pid : pids) {
      Integer jobIndex = getJobIndex(pid);
      String str = "[" + jobIndex + "]" + (pids.size() ==1 ? "+" : " ");
      String str1 = String.format("%-6s", str);
      String status = processes.get(jobIndex - 1).isAlive() ? "Running" : "Completed";
      String str2 = str1 + status;
      int length = status.length();
      String str3 = String.format("%-24s", str2);
      String str4 = str3 + "" + commandString.get(jobIndex - 1);
      PipelineUtils.writeOutput(pipelineStage, str4);
    }

    return true;
  }

  public void addJobs(long pid, Process p, String str) {
    processes.add(p);
    pids.add(pid);
    commandString.add(str);
  }

  public Integer getJobIndex(long pid) {
    return pids.indexOf(pid) + 1;
  }
}
