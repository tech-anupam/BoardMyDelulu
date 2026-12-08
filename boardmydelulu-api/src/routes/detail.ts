import { Router } from "express";
import {
  extractColorHex,
  fetchHtml,
  jsonError,
  jsonOk,
  resolveMyInstantsUrl,
  type SoundDetail,
} from "../scraper.js";

const router = Router();

router.get("/", async (req, res) => {
  const id = req.query.id as string | undefined;
  if (!id) return jsonError(res, "Query parameter 'id' is required, example: ?id=akh-26815", 400);
  try {
    const cleanId = id.trim().replace(/^\/+|\/+$/g, "");
    const pageUrl = `https://www.myinstants.com/en/instant/${encodeURIComponent(cleanId)}/`;
    const $ = await fetchHtml(pageUrl);
    const title = $("h1#instant-page-title").text().trim();
    const mainBtn = $("button#instant-page-button-element");
    const onclick = mainBtn.attr("onclick") ?? "";
    const rawMp3 =
      mainBtn.attr("data-url") || onclick.match(/play\(\s*['"]([^'"]+)['"]/)?.[1] || "";
    const description = $("div#instant-page-description p")
      .map((_, el) => $(el).text().trim())
      .get()
      .filter(Boolean)
      .join("\n");
    const tags: string[] = [];
    $("div#instant-page-tags a").each((_, el) => {
      const t = $(el).text().trim();
      if (t) tags.push(t);
    });
    const favoritesText = $("div#instant-page-likes b").first().text().trim();
    const favorites = favoritesText.replace(/users?/i, "").trim() || "0";

    const siblingDivs = $("div#instant-page-likes").nextAll("div");
    let authorDiv = siblingDivs
      .filter((_, el) => {
        const txt = $(el).text();
        return /uploaded by/i.test(txt) || $(el).find('a[href*="/profile/"]').length > 0;
      })
      .first();
    if (!authorDiv.length) {
      authorDiv = siblingDivs.first();
    }

    const uploaderLink = authorDiv.find('a[href*="/profile/"]').first().length
      ? authorDiv.find('a[href*="/profile/"]').first()
      : authorDiv.find("a").first();
    const username = uploaderLink.text().trim();
    const uploaderUrl = resolveMyInstantsUrl(uploaderLink.attr("href") ?? "");
    const authorText = authorDiv.text().trim();
    const views =
      authorText.match(/([\d,.KkMm]+)\s*views/i)?.[1] ??
      authorText.replace("views", "").replace(`Uploaded by ${username} - `, "").trim();

    const padColorHex = extractColorHex(
      $("div#instant-page-button-background").attr("style") ??
        $("div.large-button-background").attr("style")
    );

    const detail: SoundDetail = {
      id: cleanId,
      url: pageUrl,
      title,
      mp3: resolveMyInstantsUrl(rawMp3),
      description,
      tags,
      favorites,
      views: views || "0",
      uploader: { username, url: uploaderUrl },
      padColorHex,
    };
    jsonOk(res, detail);
  } catch {
    jsonError(res, "Sound not found");
  }
});

export default router;
