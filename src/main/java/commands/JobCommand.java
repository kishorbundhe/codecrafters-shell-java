package commands;

import java.util.*;

import pipe.PipelineStage;

public class JobCommand implements Command {

  public static List<Long> jobs = new LinkedList<>();

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    return true;
  }

  public void addJobs(long pid) {
    jobs.add(pid);
  }

  public Integer getJobIndex(long pid) {
    return jobs.indexOf(pid)+1;
  }
}
