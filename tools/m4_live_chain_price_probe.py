#!/usr/bin/env python3
"""One normal GET of a public Magnit product page; NEVER claims local stock.

This independent source gate is not a scraper or hidden API client. It checks
robots.txt first, performs a single allowed GET without redirecting, and
records a price ONLY when title, mass and an exact visible post-heading price
all appear on the same official SKU page. A CI source-access failure is FAIL,
not a synthetic price. Nothing about the user's address or profile is sent.
"""
import argparse
from datetime import datetime, timezone
import hashlib
from html.parser import HTMLParser
import json
from pathlib import Path
import re
import zlib
from urllib import robotparser
from urllib.error import HTTPError, URLError
from urllib.request import Request, build_opener, HTTPRedirectHandler
from urllib.parse import urlsplit

ROOT = "https://magnit.ru"
SKU = ROOT + "/product/3152910005-ris_dlinnozernyy_2_sort_800g_6"
BUCKWHEAT_SKU = ROOT + "/product/1342500014-grechka_yadritsa_mistral_900g"
PRODUCTS = {
    "rice": {"url": SKU, "terms": ("рис", "длиннозер"), "grams": 800},
    "buckwheat": {
        "url": BUCKWHEAT_SKU,
        "terms": ("крупа", "гречнев"),
        "grams": 900
    },
    "oats": {
        "url": ROOT + "/product/3284010204-moya_tsena_krupa_gerkules_fas_400g_6",
        "terms": ("хлопья", "овсян"), "grams": 400
    },
    "millet": {
        "url": ROOT + "/product/3139480009-krupa_psheno_1s_fas_800g_6",
        "terms": ("пшено",), "grams": 800
    },
    "lentils": {
        "url": ROOT + "/product/1000567452-premiere_of_taste_chechevitsa_krasnaya_kolot_0_45kg_p_up",
        "terms": ("чечевица",), "grams": 450
    },
    "flour": {
        "url": ROOT + "/product/1042229921-muka_pshenichnaya_khlebopekarnaya_2kg",
        "terms": ("мука", "пшенич"), "grams": 2000
    },
    "pasta": {
        "url": ROOT + "/product/1319600015-makfa_makarony_rozhki_v_s_450g_20",
        "terms": ("макароны",), "grams": 450
    },
    "chicken": {
        "url": ROOT + "/product/1000233462-file_tsb_okhl_lotok_1_kg_v_lotok_ooo_soyuzptitseprom_5",
        "terms": ("филе", "цыпленка"), "grams": 1000
    },
    "carrot": {
        "url": ROOT + "/product/1445100176-morkov_mytaya_fasovannaya_1upak",
        "terms": ("морковь",), "grams": 1000
    },
    "cottage_cheese": {
        "url": ROOT + "/product/1000091079-korovka_iz_korenovki_tvorog_5_180g_fl_p_kmkk_12",
        "terms": ("творог", "5%"), "grams": 180
    },
    "cheese": {
        "url": ROOT + "/product/8000032665-moloka_voz_syr_gauda_gold_45_180g_flp_belsyr",
        "terms": ("сыр", "гауда"), "grams": 180
    },
    "mushroom": {
        "url": ROOT + "/product/9019013117-griby_shampinony_400g",
        "terms": ("шампиньоны",), "grams": 400
    },
    "potato": {
        "url": ROOT + "/product/9072651210-kartofel_1kg",
        "terms": ("картофель",), "grams": 2000
    },
    "cucumber": {
        "url": ROOT + "/product/3412110001-ogurtsy_gladkie",
        "terms": ("огурцы",), "grams": 500
    },
    "tomato": {
        "url": ROOT + "/product/1445100286-tomaty_600g",
        "terms": ("томаты",), "grams": 600
    },
    "broccoli": {
        "url": ROOT + "/product/1000348801-premiere_of_taste_kapusta_brokkoli_bystrozamorozhennaya_400g_polietilenovaya_upakovka_ooo_agama_roya",
        "terms": ("брокколи",), "grams": 400
    },
    "cod": {
        "url": ROOT + "/product/1000239574-treska_file_600g",
        "terms": ("треска", "филе"), "grams": 600
    },
    "tofu": {
        "url": ROOT + "/product/1000237883-syr_tofu_selskiy_dom_klassicheskiy_4_8_250g",
        "terms": ("тофу",), "grams": 250
    },
    "yogurt": {
        "url": ROOT + "/product/8000094915-solnyshko_kubani_yogurt_natur_2_5_160g_pl_st_molpromkuban",
        "terms": ("йогурт", "натуральн"), "grams": 160
    },
    "salmon": {
        # Plain frozen salmon fillet, skin-on. The official page shows an
        # exact 700g offer and its visible total price. Price evidence only;
        # it does not certify retailer-SKU nutrition or allergen traces.
        "url": ROOT + "/product/1000128708-pf_iz_ryby_file_lososya_s_kozhey_izgot_iz_morozh_syrya_sp_gm",
        "terms": ("филе", "лосос", "кожей"), "grams": 700
    },
    "onion": {
        "url": ROOT + "/product/9072651204-luk_repchatyy",
        "terms": ("лук", "репчатый"), "grams": 700
    },
    "garlic": {
        "url": ROOT + "/product/3412060011-chesnok",
        "terms": ("чеснок",), "grams": 100
    },
    "cabbage": {
        "url": ROOT + "/product/9072651205-kapusta_belokochannaya_1kg",
        "terms": ("капуста", "белокочанная"), "grams": 3000
    },
    # Second bounded coverage pass for actual 33-product week.
    # Only official public SKU pages with observed name + packed mass.
    "apple": {
        "url": ROOT + "/product/9039215501-yabloki_novyy_urozhay",
        "terms": ("яблок",), "grams": 800
    },
    "turkey": {
        "url": ROOT + "/product/1000261026-indilayt_file_grudki_indeyki_okhl500g_lotok_penzamolinvest_4",
        "terms": ("филе", "индейк"), "grams": 500
    },
    "lemon": {
        "url": ROOT + "/product/9072651504-limony",
        "terms": ("лимон",), "grams": 400
    },
    "pear": {
        "url": ROOT + "/product/1000521260-grushi_golden",
        "terms": ("груш",), "grams": 700
    },
    "bell_pepper": {
        "url": ROOT + "/product/1444282021-perets_zhyeltyy_1kg",
        "terms": ("перец", "сладкий"), "grams": 300
    },
    "zucchini": {
        "url": ROOT + "/product/3412080003-kabachki",
        "terms": ("кабачк",), "grams": 700
    },
    "milk": {
        # Explicit gram-packaged milk; do NOT assume grams from mL or L.
        "url": ROOT + "/product/1000091750-moloko_vkusnoteevo_ultrapasterizovannoe_3_2_900g",
        "terms": ("молоко", "вкуснотеево"), "grams": 900
    },
    "beef": {
        # Raw beef in a FIXED 260g tray, not cut-to-weight store meat,
        # a cooked convenience dish or beef dumplings.
        "url": ROOT + "/product/1000301762-steyk_miratorg_black_angus_tender_mramornaya_govyadina_260g",
        "terms": ("стейк", "говядина"), "grams": 260
    },
    "banana": {
        # Retail 1kg includes peel; recipe grams use peeled edible fruit.
        "url": ROOT + "/product/9072651501-banany",
        "terms": ("бананы",), "unit": "unpeeled_g", "quantity": 1000,
    },
    "chickpeas": {
        # 400g can includes liquid; recipes use the drained contents only.
        "url": ROOT + "/product/8000013399-green_ribbon_nut_400g_zh_b_s_kl",
        "terms": ("нут", "green ribbon"),
        "unit": "net_with_liquid_g", "quantity": 400,
    },
    "egg": {
        # 10 eggs is a COUNT, not 600g of edible egg contents.
        "url": ROOT + "/product/3454700001-yaytso_stolovoe_s1_10sht_boks_20",
        "terms": ("яйц",), "unit": "piece", "quantity": 10,
    },
    "oil": {
        # 900mL is a VOLUME, not 900g: density is not assumed.
        "url": ROOT + "/product/1000029331-maslo_podsolnechnoe_rafinirovannoe_dezodorirovannoe_900ml",
        "terms": ("масло", "подсолнеч"), "unit": "ml", "quantity": 900,
    },
}
AGENT = "FoodPlanAI-public-price-check/0.2 (read-only)"
PRICE = re.compile(
    r"^((?:\d{1,3}(?:\s\d{3})+|\d{1,6}))(?:[.,](\d{1,2}))?\s*₽$"
)

MAX_HTML = 3_000_000


class RetailVisibleText(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.parts = []
        self.h1_end = None
        self.hidden_tags = []
        self.heading = False
        self.h1_parts = []

    def handle_starttag(self, tag, attrs):
        attributes = dict(attrs)
        hidden = tag in {"script", "style", "template", "del", "s", "strike"}
        hidden |= attributes.get("aria-hidden") == "true"
        hidden |= "display:none" in attributes.get("style", "").replace(" ", "").lower()
        if hidden:
            self.hidden_tags.append(tag)
        if tag == "h1" and not self.hidden_tags:
            self.heading = True

    def handle_endtag(self, tag):
        if tag == "h1" and self.heading:
            self.heading = False
            self.h1_end = len(self.parts)
        if tag in self.hidden_tags:
            self.hidden_tags.remove(tag)

    def handle_data(self, data):
        if self.hidden_tags or not data.strip():
            return
        value = " ".join(data.split())
        if self.heading:
            self.h1_parts.append(value)
        self.parts.append(value)


def parse_public_sku(html, requested_url=SKU):
    case = next((config for config in PRODUCTS.values()
                 if config["url"] == requested_url), None)
    if case is None:
        raise ValueError("UNLISTED_PRODUCT")
    if not isinstance(html, bytes) or len(html) > MAX_HTML or not html.strip():
        raise ValueError("EMPTY_OR_OVERSIZED")
    if urlsplit(requested_url).netloc != "magnit.ru" or not re.fullmatch(
        r"/product/[A-Za-z0-9_-]+", urlsplit(requested_url).path
    ):
        raise ValueError("INVALID_PRODUCT_URL")
    parser = RetailVisibleText()
    parser.feed(html.decode("utf-8", errors="strict"))
    title = " ".join(parser.h1_parts).strip()
    if not title or parser.h1_end is None:
        raise ValueError("SKU_TITLE_OR_PACK_MISMATCH")
    grams = case.get("grams")
    # Mass, piece-count and volume are different physical quantities.
    # In particular, 10 eggs != 600g edible contents and 900mL oil != 900g.
    if grams is not None:
        mass_tokens = [str(grams) + r"\s*г"]
        if grams % 1000 == 0:
            mass_tokens.append(str(grams // 1000) + r"\s*кг")
        pack_pattern = re.compile(r"(?<![\d,.])(?:" + "|".join(mass_tokens) +
                                  r")(?![а-я\d])", re.IGNORECASE)
    elif case.get("unit") == "piece":
        pack_pattern = re.compile(
            rf"(?<![\d,.]){case['quantity']}\s*(?:шт\.?|штук)(?![а-я\d])",
            re.IGNORECASE)
    elif case.get("unit") == "ml":
        pack_pattern = re.compile(
            rf"(?<![\d,.]){case['quantity']}\s*мл(?![а-я\d])",
            re.IGNORECASE)
    elif case.get("unit") in {"unpeeled_g", "net_with_liquid_g"}:
        # Gross weight printed on retail packaging cannot fulfill recipe
        # grams measured on peeled/drained edible portion.
        quantity = case["quantity"]
        tokens = [str(quantity) + r"\s*г"]
        if quantity % 1000 == 0:
            tokens.append(str(quantity // 1000) + r"\s*кг")
        pack_pattern = re.compile(
            r"(?<![\d,.])(?:" + "|".join(tokens) + r")(?![а-я\d])",
            re.IGNORECASE)
    else:
        raise ValueError("UNSUPPORTED_PACK_UNIT")
    if not pack_pattern.search(title):
        raise ValueError("SKU_TITLE_OR_PACK_MISMATCH")
    lower = title.lower().replace("ё", "е")
    if not all(term in lower for term in case["terms"]):
        raise ValueError("UNRELATED_PRODUCT")
    all_text = " ".join(parser.parts).lower()
    if any(s in all_text for s in (
        "checking your browser", "access denied", "verify you are human",
        "подозрительная активность", "доступ ограничен", "captcha"
    )):
        raise ValueError("ACCESS_GATE")
    # Only a compact block after the unique main heading can supply price.
    # Do not take unrelated product prices from "Похожие".
    following = parser.parts[parser.h1_end:parser.h1_end + 18]
    for text in following:
        if text.casefold().strip() in {
            "похожие", "похожие товары", "вам может понравиться",
            "с этим товаром покупают", "рекомендуем", "рекомендации"
        }:
            break
        match = PRICE.fullmatch(text.replace("\u200a", " ").replace("\u202f", " "))
        if match:
            rub, kop = match.groups()
            kopeks = int(re.sub(r"\s+", "", rub)) * 100 + int(
                (kop or "0").ljust(2, "0")
            )
            if 1 <= kopeks <= 10_000_000:
                return {
                    "product_url": requested_url,
                    "product_title": title,
                    **({"pack_grams": grams} if grams is not None else {
                        "pack_unit": case["unit"],
                        "pack_quantity": case["quantity"],
                        "purchase_count_from_grams_proven": False,
                    }),
                    "visible_price_kopeks": kopeks,
                    "price_kind": "APPROXIMATE_CHAIN_PUBLIC_PRICE",
                    "checkout_price_verified": False,
                    "allergens_verified": False,
                }
    raise ValueError("VISIBLE_CURRENT_PRICE_NOT_FOUND")


def fetch_once(url):
    # The default redirect handler must not silently move to another SKU.
    class RefuseRedirect(HTTPRedirectHandler):
        def redirect_request(self, request, fp, code, msg, headers, newurl):
            raise ValueError("REDIRECT_REFUSED")
    opener = build_opener(RefuseRedirect())
    request = Request(url, headers={
        "User-Agent": AGENT,
        "Accept-Encoding": "gzip",
    })
    with opener.open(request, timeout=15) as response:
        if response.status != 200 or response.url != url:
            raise ValueError("UNEXPECTED_RESPONSE")
        raw = response.read(MAX_HTML + 1)
        if len(raw) > MAX_HTML:
            raise ValueError("OVERSIZED_RESPONSE")
        return decode_content_body(raw, response.headers.get("Content-Encoding"))


def decode_content_body(raw, content_encoding):
    """Decode the HTTP content coding with a strict post-decode size limit."""
    if not isinstance(raw, bytes) or len(raw) > MAX_HTML:
        raise ValueError("EMPTY_OR_OVERSIZED_RESPONSE")
    encoding = (content_encoding or "identity").strip().lower()
    if encoding in {"", "identity"}:
        return raw
    if encoding not in {"gzip", "x-gzip"}:
        raise ValueError("UNSUPPORTED_CONTENT_ENCODING")

    decompressor = zlib.decompressobj(16 + zlib.MAX_WBITS)
    try:
        body = decompressor.decompress(raw, MAX_HTML + 1)
        if len(body) > MAX_HTML or decompressor.unconsumed_tail:
            raise ValueError("OVERSIZED_DECOMPRESSED_RESPONSE")
        remaining = MAX_HTML + 1 - len(body)
        body += decompressor.flush(remaining)
    except zlib.error as exc:
        raise ValueError("INVALID_GZIP_RESPONSE") from exc
    if len(body) > MAX_HTML:
        raise ValueError("OVERSIZED_DECOMPRESSED_RESPONSE")
    if not decompressor.eof or decompressor.unused_data:
        raise ValueError("INVALID_GZIP_RESPONSE")
    return body


def probe(fetch=fetch_once, product="rice"):
    if product not in PRODUCTS:
        raise ValueError("UNLISTED_PRODUCT")
    sku = PRODUCTS[product]["url"]
    result = {
        "source": "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE",
        "checked_at_utc": datetime.now(timezone.utc).isoformat(),
        "status": "NOT_VERIFIED",
        "source_url": sku,
        "ingredient_id": product,
        "price_kind": "APPROXIMATE_CHAIN_PUBLIC_PRICE",
        "checkout_price_verified": False,
        "address_required": False,
    }
    try:
        robots_bytes = fetch(ROOT + "/robots.txt")
        robots = robotparser.RobotFileParser()
        robots.parse(robots_bytes.decode("utf-8").splitlines())
        if not robots.can_fetch(AGENT, sku):
            raise ValueError("ROBOTS_DENIED")
        raw = fetch(sku)
        parsed = parse_public_sku(raw, requested_url=sku)
        result.update(parsed)
        # Hash the decoded HTTP entity bytes that the parser actually inspected.
        result["source_sha256"] = hashlib.sha256(raw).hexdigest()
        result["status"] = "VERIFIED_PUBLIC_CHAIN_PRICE"
    except (ValueError, UnicodeError, OSError, HTTPError, URLError) as e:
        result["reason"] = type(e).__name__ + (
            ":" + str(e)[:70] if isinstance(e, ValueError) else ""
        )
    return result


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--output", required=True)
    ap.add_argument("--product", choices=sorted(PRODUCTS), default="rice")
    args = ap.parse_args()
    result = probe(product=args.product)
    target = Path(args.output)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n",
                      encoding="utf-8")
    print("M4 public chain price source:", result["status"],
          result.get("reason", ""),
          "cost_kopeks:", result.get("visible_price_kopeks", "UNKNOWN"))


if __name__ == "__main__":
    main()
