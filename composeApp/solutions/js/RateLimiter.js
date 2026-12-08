// Sliding-window log: allow a request at t if fewer than `limit` allowed
// requests are in (t - window, t]. Returns 1/0 per timestamp.
function solution(limit, window, timestamps) {
  const allowed = [];
  let head = 0; // allowed[head..] is the live window
  return timestamps.map((t) => {
    while (head < allowed.length && allowed[head] <= t - window) head++;
    if (allowed.length - head < limit) {
      allowed.push(t);
      return 1;
    }
    return 0;
  });
}
