export type Topic = { id: number; name: string; slug: string };

/** Under /topics, so a topic called "Settings" doesn't clash with the Settings page. */
export const topicPath = (slug: string) => `/topics/${slug}`;
