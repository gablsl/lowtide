import "server-only";

export type Article = {
  id: number;
  source: string;
  topic: string;
  title: string;
  url: string;
  excerpt: string;
  imageUrl: string | null;
  publishedAt: string;
};

export type Feed = {
  id: number;
  name: string;
  topic: string;
  url: string;
  enabled: boolean;
  lastCheckedAt: string | null;
  lastError: string | null;
};

export type FeedResult = {
  source: string;
  newArticles: number;
  error: string | null;
};

/** The API understood the request, but said no. Its message can be shown on the page. */
export class ApiError extends Error {}

// Only the Next.js server talks to the API, so the browser never needs this address.
const API_URL = process.env.API_URL ?? "http://localhost:8080";

async function request(path: string, method = "GET", body?: object): Promise<Response> {
  const response = await fetch(`${API_URL}${path}`, {
    method,
    cache: "no-store",
    headers: body && { "Content-Type": "application/json" },
    body: body && JSON.stringify(body),
  });
  if (response.status === 400) {
    const error = await response.json();
    throw new ApiError(error.message ?? "The API didn't accept this");
  }
  if (!response.ok) throw new Error(`The API answered with status ${response.status}`);
  return response;
}

export async function getEdition(): Promise<Article[]> {
  return (await request("/api/edition")).json();
}

export async function getFeeds(): Promise<Feed[]> {
  return (await request("/api/feeds")).json();
}

export async function refreshFeeds(): Promise<FeedResult[]> {
  return (await request("/api/refresh", "POST")).json();
}

export async function addFeed(url: string, topic: string): Promise<Feed> {
  return (await request("/api/feeds", "POST", { url, topic })).json();
}

export async function setFeedEnabled(id: number, enabled: boolean): Promise<void> {
  await request(`/api/feeds/${id}`, "PATCH", { enabled });
}

export async function deleteFeed(id: number): Promise<void> {
  await request(`/api/feeds/${id}`, "DELETE");
}
