export type Topic = { id: number; name: string; slug: string };

export const topicPath = (slug: string) => `/topics/${slug}`;
