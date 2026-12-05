export type JobStatus =
  | "PENDING"
  | "QUEUED"
  | "RUNNING"
  | "SUCCEEDED"
  | "FAILED"
  | "CANCELLED"
  | "TIMED_OUT";

export interface Job {
  id: string;
  name: string;
  status: JobStatus;
  workerId?: string;
  createdAt: string;
  completedAt?: string;
  durationMs?: number;
}

export interface JobSubmission {
  name: string;
  payload: Record<string, unknown>;
  priority?: number;
  timeoutSeconds?: number;
  maxRetries?: number;
}
