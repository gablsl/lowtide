import "server-only";
import { api } from "@/lib/api-client";
import type { Topic } from "@/lib/topic";

export const getTopics = () => api<Topic[]>("/topics");

export const createTopic = (name: string) => api<Topic>("/topics", { method: "POST", body: { name } });

export const renameTopic = (id: number, name: string) =>
  api<Topic>(`/topics/${id}`, { method: "PATCH", body: { name } });

export const deleteTopic = (id: number) => api<void>(`/topics/${id}`, { method: "DELETE" });
