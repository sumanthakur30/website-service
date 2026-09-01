-- Platform template for Astrology tenants. Does not change HCP / classic-school sites.
INSERT INTO website_template (
  code, name, description, theme_json, homepage_json, navigation_json, seo_json, sort_order
) VALUES (
  'jyotish-site',
  'Jyotish / Pandit site',
  'Consultation site: hero, about Pandit Ji, services, puja, kundli, and contact. Not a school template.',
  '{
    "primaryColor":"#7a1f2b",
    "secondaryColor":"#c9a56a",
    "tagline":"Parampara, Jyotish aur Margdarshan",
    "footerBlurb":"Traditional Jyotish-based guidance. Not a guarantee of medical, financial, legal or life outcomes."
  }'::jsonb,
  '[
    {
      "type":"HERO",
      "enabled":true,
      "order":10,
      "content":{
        "title":"अपने जीवन के प्रश्नों का ज्योतिषीय मार्गदर्शन पाएँ",
        "subtitle":"जन्म कुंडली, करियर, विवाह, मुहूर्त और पूजा — व्यक्तिगत परामर्श।",
        "ctaLabel":"परामर्श बुक करें"
      }
    },
    {
      "type":"ABOUT_PANDIT",
      "enabled":true,
      "order":20,
      "content":{
        "title":"पंडित जी के बारे में",
        "body":"ज्योतिष, हस्तरेखा, रत्न विज्ञान और वास्तुशास्त्र में व्यक्तिगत मार्गदर्शन। पूर्व नियुक्ति आवश्यक।"
      }
    },
    {
      "type":"SERVICES",
      "enabled":true,
      "order":30,
      "content":{
        "title":"सेवाएँ",
        "items":[
          {"label":"कुंडली","path":"/kundli"},
          {"label":"पूजा व अनुष्ठान","path":"/puja"},
          {"label":"मुहूर्त","path":"/muhurat"}
        ]
      }
    },
    {
      "type":"CONTACT_CTA",
      "enabled":true,
      "order":40,
      "content":{"title":"संपर्क","ctaLabel":"व्हाट्सऐप"}
    },
    {"type":"FOOTER","enabled":true,"order":100,"content":{}}
  ]'::jsonb,
  '[
    {"label":"होम","path":"/","order":10},
    {"label":"पंडित जी","path":"/about","order":20},
    {"label":"ज्योतिष","path":"/jyotish","order":30},
    {"label":"पूजा","path":"/puja","order":40},
    {"label":"कुंडली","path":"/kundli","order":50},
    {"label":"सेवाएँ","path":"/services","order":60},
    {"label":"संपर्क","path":"/contact","order":70}
  ]'::jsonb,
  '{
    "defaultTitle":"JhaAstro",
    "defaultDescription":"Jyotish consultation, Kundli, Puja and Muhurat — by prior appointment."
  }'::jsonb,
  30
)
ON CONFLICT (code) DO UPDATE SET
  name = EXCLUDED.name,
  description = EXCLUDED.description,
  theme_json = EXCLUDED.theme_json,
  homepage_json = EXCLUDED.homepage_json,
  navigation_json = EXCLUDED.navigation_json,
  seo_json = EXCLUDED.seo_json,
  sort_order = EXCLUDED.sort_order,
  active = TRUE;
