import { load, type CheerioAPI } from "cheerio";
import type { Response } from "express";

const BASE_URL = "https://www.myinstants.com";
const USER_AGENT =
  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

export interface Sound {
  id: string;
  title: string;
  url: string;
  mp3: string;
  padColorHex?: string;
}

export interface Uploader {
  username: string;
  url: string;
}

export interface SoundDetail {
  id: string;
  url: string;
  title: string;
  mp3: string;
  description: string;
  tags: string[];
  favorites: string;
  views: string;
  uploader: Uploader;
  padColorHex?: string;
}

const AUTHOR = "Anupam Jha (tech-anupam)";

export function resolveMyInstantsUrl(pathOrUrl: string): string {
  const trimmed = pathOrUrl.trim();
  if (!trimmed) return "";
  if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed;
  if (trimmed.startsWith("//")) return `https:${trimmed}`;
  return trimmed.startsWith("/") ? `${BASE_URL}${trimmed}` : `${BASE_URL}/${trimmed}`;
}

export function extractColorHex(style?: string): string | undefined {
  if (!style) return undefined;
  const hexMatch = style.match(/#[0-9a-fA-F]{6}|#[0-9a-fA-F]{3}/);
  if (hexMatch) {
    const h = hexMatch[0];
    if (h.length === 4) {
      return `#${h[1]}${h[1]}${h[2]}${h[2]}${h[3]}${h[3]}`.toUpperCase();
    }
    return h.toUpperCase();
  }
  const rgbMatch = style.match(/rgb\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*\)/);
  if (rgbMatch) {
    const toHex = (n: string) => Math.max(0, Math.min(255, Number(n))).toString(16).padStart(2, "0");
    return `#${toHex(rgbMatch[1])}${toHex(rgbMatch[2])}${toHex(rgbMatch[3])}`.toUpperCase();
  }
  return undefined;
}

export async function fetchHtml(url: string): Promise<CheerioAPI> {
  const response = await fetch(url, {
    headers: {
      "User-Agent": USER_AGENT,
      Accept: "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
      "Accept-Language": "en-US,en;q=0.9",
      Referer: `${BASE_URL}/`,
    },
    redirect: "follow",
  });
  if (!response.ok) {
    throw new Error(`Fetch failed: HTTP ${response.status}`);
  }
  const html = await response.text();
  return load(html);
}

export function parseSounds($: CheerioAPI): Sound[] {
  const sounds: Sound[] = [];
  const seen = new Set<string>();
  $("div.instant").each((_, el) => {
    const link = $(el).find("a.instant-link").first();
    if (!link.length) return;
    const title = link.text().trim();
    const href = link.attr("href") ?? "";
    const url = resolveMyInstantsUrl(href);
    const id = href.replace(/^\/(?:[a-z]{2}\/)?instant\//i, "").replace(/\/$/, "");
    const btn = $(el).find("button.small-button").first();
    const onclick = btn.attr("onclick") ?? "";
    const dataUrl = btn.attr("data-url") ?? "";
    const match = onclick.match(/play\(\s*['"]([^'"]+)['"]/);
    const rawMp3 = match?.[1] ?? dataUrl;
    if (title && rawMp3 && !seen.has(id)) {
      seen.add(id);
      const bgStyle = $(el).find("div.small-button-background").first().attr("style");
      sounds.push({
        id,
        title,
        url,
        mp3: resolveMyInstantsUrl(rawMp3),
        padColorHex: extractColorHex(bgStyle),
      });
    }
  });
  return sounds;
}

export function jsonOk<T>(res: Response, data: T): void {
  res.status(200).json({ status: 200, author: AUTHOR, data });
}

export function jsonError(res: Response, message: string, status = 404): void {
  res.status(status).json({ status, author: AUTHOR, message });
}
