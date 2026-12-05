use std::time::Duration;

#[derive(Debug, Clone)]
pub struct ExecutionRequest {
    pub job_id: String,
    pub command: String,
    pub arguments: Vec<String>,
    pub timeout: Duration,
}

#[derive(Debug)]
pub struct ExecutionResult {
    pub job_id: String,
    pub exit_code: Option<i32>,
    pub stdout: Vec<u8>,
    pub stderr: Vec<u8>,
    pub duration: Duration,
}

#[derive(Debug)]
pub enum ExecutionError {
    Timeout,
    Failed(String),
    Cancelled,
}

pub trait Executor {
    fn execute(
        &self,
        request: ExecutionRequest,
    ) -> Result<ExecutionResult, ExecutionError>;
}
