package commands;


import java.util.Objects;

public class JobDetails {
  public JobDetails(int jobNumber, Process process, Long pid, String commandString) {
    this.jobNumber = jobNumber;
    this.process = process;
    this.pid = pid;
    this.commandString = commandString;
  }

  private int jobNumber;
  private Process process;
  private Long pid;
  private String commandString;

  public Process getProcess() {
    return process;
  }

    public int getJobNumber() {
        return jobNumber;
    }

    public void setJobNumber(int jobNumber) {
        this.jobNumber = jobNumber;
    }

    public void setProcess(Process process) {
    this.process = process;
  }

  public Long getPid() {
    return pid;
  }

  public void setPid(Long pid) {
    this.pid = pid;
  }

  public String getCommandString() {
    return commandString;
  }

  public void setCommandString(String commandString) {
    this.commandString = commandString;
  }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        JobDetails that = (JobDetails) o;
        return Objects.equals(pid, that.pid);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(pid);
    }
}
