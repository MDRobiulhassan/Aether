package worker

import (
    "context"
    "time"
)

type Job struct {
    ID      string
    Type    string
    Payload []byte
}

type Result struct {
    JobID       string
    Output      []byte
    Error       string
    StartedAt   time.Time
    CompletedAt time.Time
}

type Executor interface {
    Execute(ctx context.Context, job Job) (Result, error)
}

type Worker struct {
    ID       string
    Executor Executor
}

func (w *Worker) Run(
    ctx context.Context,
    jobs <-chan Job,
    results chan<- Result,
) {
    for {
        select {
        case <-ctx.Done():
            return

        case job, ok := <-jobs:
            if !ok {
                return
            }

            startedAt := time.Now()
            result, err := w.Executor.Execute(ctx, job)

            result.JobID = job.ID
            result.StartedAt = startedAt
            result.CompletedAt = time.Now()

            if err != nil {
                result.Error = err.Error()
            }

            select {
            case results <- result:
            case <-ctx.Done():
                return
            }
        }
    }
}
