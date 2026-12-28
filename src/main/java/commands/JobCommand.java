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
      String reaping = getReaping(i);
      PipelineUtils.writeOutput(pipelineStage, reaping, true);
    }
    removeJobs();
    return true;
  }

  public static boolean reapOnlyCompletedJobs(PipelineStage pipelineStage) {
    for (int i = 0; i < jobs.size(); i++) {
      if (jobs.get(i).getProcess().isAlive()) continue;
      String reaping = getReaping(i);
      PipelineUtils.writeOutput(pipelineStage, reaping, true);
    }
    removeJobs();
    return true;
  }

  private static String getReaping(int i) {
    final JobDetails jobDetails = jobs.get(i);
    Integer jobNumber = jobDetails.getJobNumber();
    String str = "[" + jobNumber + "]" + marker(i);
    String str1 = String.format("%-6s", str);
    final String status = getStatus(jobDetails);
    String str2 = str1 + status;
    String str3 = String.format("%-24s", str2);
    String str4 = str3 + "" + getCommand(jobDetails);
    return str4;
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

  // 1, jobCounter=2
  public JobDetails addJobs(long pid, Process p, String commandString) {
    int andIncrement = jobCounter.getAndIncrement();
    System.out.printf(
        "addJobs: adding job=%d pid=%d processAlive=%s command=\"%s\" jobsBefore=%d%n",
        andIncrement, pid, p != null && p.isAlive(), commandString, jobs.size());
    JobDetails jobDetails = new JobDetails(andIncrement, p, pid, commandString);
    jobs.add(jobDetails);
    System.out.printf("addJobs: added job=%d jobsAfter=%d%n", andIncrement, jobs.size());
    return jobDetails;
  }

  public static void removeJobs() {
    List<JobDetails> list =
        jobs.stream().filter(jobDetails -> jobDetails.getProcess().isAlive()).toList();
    list.forEach(_ -> jobCounter.getAndDecrement());
    System.out.printf("jobCounter: " + jobCounter);
    jobs = new ArrayList<>(list);
  }
}
