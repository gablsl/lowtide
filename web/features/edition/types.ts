export type Article = {
  id: number;
  source: string;
  topic: string;
  title: string;
  url: string;
  excerpt: string;
  imageUrl: string | null;
  publishedAt: string;
  read: boolean;
  favorite: boolean;
};
