package commands;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import pipe.PipelineStage;
import pipe.PipelineUtils;

public class JobCommand implements Command {

  private static List<JobDetails> jobs = new ArrayList<>();
  private static AtomicInteger jobCounter = new AtomicInteger(1);

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    for (int i = 0; i < jobs.size(); i++) {
      final JobDetails jobDetails = jobs.get(i);
      Integer jobNumber = jobDetails.getJobNumber();
      String str = "[" + jobNumber + "]" + marker(i);
      String str1 = String.format("%-6s", str);
      final String status = getStatus(jobDetails);
      String str2 = str1 + status;
      String str3 = String.format("%-24s", str2);
      String str4 = str3 + "" + getCommand(jobDetails);
      PipelineUtils.writeOutput(pipelineStage, str4, true);
    }
    removeJobs();

    return true;
  }

  private static String getStatus(JobDetails jobDetails) {
    return jobDetails.getProcess().isAlive() ? JobStatus.Running.name() : JobStatus.Done.name();
  }

  private static String getCommand(JobDetails jobDetails) {
    String str = jobDetails.getCommandString();
    String status = getStatus(jobDetails);
    if (status.equalsIgnoreCase(JobStatus.Done.name())) {
      int lastIndexOf = str.lastIndexOf("&");
      return str.substring(0, lastIndexOf);
    } else {
      return str;
    }
  }

  private static String marker(int i) {
    boolean secondLastElement = jobs.size() - 2 == i;
    boolean lastElement = jobs.size() - 1 == i;
    if (secondLastElement) {
      return "-";
    } else if (lastElement) {
      return "+";
    }
    return " ";
  }

  public JobDetails addJobs(long pid, Process p, String commandString) {
    JobDetails jobDetails = new JobDetails(jobCounter.getAndIncrement(), p, pid, commandString);
    jobs.add(jobDetails);
    return jobDetails;
  }

  public static void removeJobs() {
    jobs = new ArrayList<>(jobs.stream().filter(jobDetails -> jobDetails.getProcess().isAlive()).toList());
  }
}
