ALTER TABLE public.bean_tierlist
  ADD COLUMN IF NOT EXISTS announcement text NOT NULL DEFAULT '';

GRANT SELECT (announcement) ON TABLE public.bean_tierlist TO anon, authenticated;
GRANT UPDATE (announcement) ON TABLE public.bean_tierlist TO authenticated;
