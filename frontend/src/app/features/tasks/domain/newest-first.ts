import { Task } from './task';

export function newestFirst(tasks: readonly Task[]): readonly Task[] {
  return [...tasks].sort((first, second) => {
    return second.createdAt.getTime() - first.createdAt.getTime();
  });
}
