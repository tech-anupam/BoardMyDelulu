import { Router } from "express";
import { fetchHtml, parseSounds, jsonOk, jsonError } from "../scraper.js";

const router = Router();

router.get("/", async (req, res) => {
  const slug = (req.query.q as string | undefined) || "memes";
  const page = req.query.page as string | undefined;
  try {
    const encoded = encodeURIComponent(slug.trim()).replace(/%20/g, "%20");
    const pageParam = page && Number(page) > 1 ? `?page=${encodeURIComponent(page)}` : "";
    const $ = await fetchHtml(`https://www.myinstants.com/en/categories/${encoded}/${pageParam}`);
    jsonOk(res, parseSounds($));
  } catch {
    jsonError(res, "Failed to fetch category sounds");
  }
});

export default router;
