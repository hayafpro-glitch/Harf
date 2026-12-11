/* TOLQAR Keyboard Pro — Bilingual Localization Engine (Arabic RTL & English LTR) */
(function () {
  'use strict';

  const AR_RE = /[\u0600-\u06FF]/;
  const ORIG_TEXT = new WeakMap();
  const ORIG_ATTR = new WeakMap();
  const ATTRS = ['placeholder', 'title', 'aria-label', 'alt'];

  // Curated, idiomatic tech-company English dictionary for every UI string across App & Keyboard
  const DICT = {
    // Brand & Navigation
    'كيبورد تولقار برو': 'TOLQAR Keyboard Pro',
    'كيبورد تولقار برو — TOLQAR Keyboard Pro': 'TOLQAR Keyboard Pro',
    'الرئيسية': 'Home',
    'المميزات': 'Features',
    'المزيد': 'More',
    'رجوع': 'Back',
    '↩ رجوع': '↩ Back',
    'إغلاق': 'Close',
    'تم': 'Done',
    'حفظ': 'Save',
    'حفظ التعديل': 'Save Changes',
    'إلغاء': 'Cancel',
    'حذف': 'Delete',
    'تعديل': 'Edit',
    'إضافة': 'Add',
    'إزالة': 'Remove',
    'نسخ': 'Copy',
    'لصق': 'Paste',
    'قص': 'Cut',
    'مشاركة': 'Share',
    'إدراج': 'Insert',
    'إدخال': 'Enter',
    'مسافة': 'Space',
    'فتح': 'Open',
    'مسح': 'Clear',
    'تراجع': 'Undo',
    'إعادة': 'Redo',
    'تأكيد': 'Confirm',
    'تأكيد الإجراء': 'Confirm Action',
    'تأكيد الحذف': 'Confirm Delete',
    'تأكيد الحذف؟': 'Confirm delete?',
    'نعم': 'Yes',
    'لا': 'No',
    'نعم، احذف': 'Yes, Delete',
    'نعم، احذف الكل': 'Yes, Delete All',
    'نعم، تأكيد': 'Yes, Confirm',
    'إعادة التعيين': 'Reset',
    'استعادة': 'Restore',
    'استرجاع': 'Restore',
    'استيراد': 'Import',
    'تصدير': 'Export',
    'تجربة': 'Test',
    'معاينة': 'Preview',
    'تخصيص': 'Customize',
    'إعدادات': 'Settings',
    'الإعدادات': 'Settings',
    'الأدوات': 'Tools',
    'أدوات': 'Tools',
    'مركز الأدوات': 'Tool Hub',
    'الكل': 'All',
    'المفضلة': 'Favorites',
    '★ المفضلة': '★ Favorites',
    'الأخيرة': 'Recent',
    'جديد': 'New',
    'تلقائي': 'Auto',
    'مخصص': 'Custom',
    'مخصصة': 'Custom',
    'افتراضي': 'Default',
    'الأساسي': 'Default',
    'مفعّل': 'Enabled',
    'متوقف': 'Off',
    'غير مفعّل': 'Disabled',
    'متوفر': 'Available',
    'متوفرة': 'Available',
    'غير متاح': 'Unavailable',
    'غير متوفر': 'Unavailable',
    'غير متوفرة': 'Unavailable',
    'مرتبط': 'Connected',
    'قريباً': 'Coming Soon',
    'بدون': 'None',
    'لا يوجد': 'None',
    'بدون عنوان': 'Untitled',
    'الآن': 'Now',
    'اليوم': 'Today',
    'لا توجد نتائج': 'No results found',

    // Setup & Onboarding
    'نبدأ — الخطوة 1 من 2': 'Get Started — Step 1 of 2',
    'الخطوة 1 من 2': 'Step 1 of 2',
    'الخطوة 2 من 2': 'Step 2 of 2',
    'تفعيل «كيبورد تولقار برو» في النظام': 'Enable TOLQAR Keyboard Pro in System Settings',
    'اختيارها كلوحة المفاتيح الأساسية': 'Set as your default keyboard',
    '1. تفعيل كيبورد تولقار برو': '1. Enable TOLQAR Keyboard Pro',
    '2. اختيار كيبورد تولقار برو': '2. Select TOLQAR Keyboard Pro',
    'فعّل «كيبورد تولقار برو» من الإعدادات': 'Enable TOLQAR Keyboard Pro in Settings',
    'افتح القائمة ثم فعّل زر كيبورد تولقار برو وارجع هنا تلقائياً': 'Open settings, turn on TOLQAR Keyboard Pro, then return here',
    'اختر «كيبورد تولقار برو» كلوحة أساسية': 'Select TOLQAR Keyboard Pro as Default',
    'اختر كيبورد تولقار برو كلوحة أساسية': 'Select TOLQAR Keyboard Pro as default',
    'فعّل لوحة كيبورد تولقار برو': 'Enable TOLQAR Keyboard Pro',
    'تم تفعيل كيبورد تولقار برو': 'TOLQAR Keyboard Pro enabled',
    'تم اختيار كيبورد تولقار برو': 'TOLQAR Keyboard Pro selected',
    'تم تفعيل واختيار كيبورد تولقار برو بنجاح': 'TOLQAR Keyboard Pro is enabled and active',
    '✓ تم التفعيل': '✓ Enabled',
    'كل شيء جاهز': 'All set',
    'كل شيء جاهز! مرحباً بك': 'All set! Welcome to TOLQAR',
    'جارٍ فتح كيبورد تولقار برو…': 'Opening TOLQAR Keyboard Pro…',
    'اضغط الزر بالأعلى، فعّل مفتاح كيبورد تولقار برو ثم ارجع': 'Tap the button above, enable TOLQAR Keyboard Pro, then return',
    'اضغط الزر بالأسفل واختر كيبورد تولقار برو من القائمة للدخول فوراً': 'Tap the button below and pick TOLQAR Keyboard Pro to start',
    'فعّل كيبورد تولقار برو أولاً في الخطوة 1': 'Enable TOLQAR Keyboard Pro in Step 1 first',
    'تم التفعيل. الآن اختر «كيبورد تولقار برو» من القائمة.': 'Enabled! Now select TOLQAR Keyboard Pro from the picker.',
    'اللوحة غير مفعّلة بعد. فعّل «كيبورد تولقار برو» من إعدادات النظام ثم ارجع هنا.': 'Keyboard not enabled yet. Enable TOLQAR Keyboard Pro in System Settings, then return here.',
    'كيبورد تولقار برو هي لوحة المفاتيح الحالية، وجاهزة في كل التطبيقات.': 'TOLQAR Keyboard Pro is active and ready across all your apps.',
    'ذكاء وسرعة في الكتابة والتصحيح': 'Smart, Fast Typing & Autocorrect',
    'تنبؤ دقيق بالعربية والإنجليزية، كتابة بالسحب، وحاسبة فورية داخل الشريط.': 'Accurate Arabic & English prediction, glide typing, and instant inline calculator.',
    'ثيمات تولقار الزجاجية والحصرية': 'Exclusive TOLQAR Glass Themes',
    'تشكيلة ثيمات زجاجية وكربون وأوبسيديان مع محرر ألوان وخطوط وخلفيات متكامل.': 'Glass, Carbon & Obsidian themes with a full color, font, and wallpaper editor.',
    'حافظة ذكية وأدوات احترافية': 'Smart Clipboard & Pro Tools',
    'حافظة بفلاتر وتثبيت، ترجمة فورية، عبارات جاهزة، زخرفة نصوص، واستوديو ملصقات.': 'Filtered clipboard with pinning, instant translate, quick phrases, text styles, and Sticker Studio.',
    '7 أصوات كتابة وتحكّم بالخصوصية': '7 Key Sounds & Full Privacy Control',
    'اختر صوتك واهتزازك، وراجع إعدادات الخصوصية. تحتاج الترجمة إلى اتصال بالإنترنت.': 'Customize sound & haptics and control your privacy. Translation requires internet access.',
    'إعدادات الخصوصية': 'Privacy Controls',
    '7 أصوات': '7 Sounds',
    'اهتزاز ذكي': 'Smart Haptics',
    'الحافظة الذكية': 'Smart Clipboard',
    'ترجمة فورية': 'Instant Translate',
    'زخرفة': 'Text Styles',
    'اختصارات': 'Shortcuts',

    // Home & Themes
    'ابحث عن ثيم بالاسم أو اللون…': 'Search themes by name or color…',
    'ثيمات جاهزة': 'Preset Themes',
    'ثيماتي': 'My Themes',
    'مميّزة': 'Featured',
    'جرّب الكتابة': 'Try Typing',
    'اكتب أو اسحب على الحروف أو اضغط الميكروفون…': 'Type, glide across keys, or tap the mic…',
    'اكتب هنا لتجربة الإعدادات مباشرة…': 'Type here to test your settings live…',
    '＋ ثيم جديد بألوانك': '+ Create Custom Theme',
    'ثيم جديد': 'New Theme',
    'ثيم بألوانك': 'Custom Theme',
    'ثيمي': 'My Theme',
    'ثيمي المخصص': 'My Custom Theme',
    'تعديل الثيم': 'Edit Theme',
    'ثيمات تولقار': 'TOLQAR Themes',
    'جديدة — رسومات وزخارف': 'New — Patterns & Artwork',
    'تدرجات': 'Gradients',
    'هادئة': 'Minimal',
    'ألوان': 'Vibrant',
    'أورورا ونيون': 'Aurora & Neon',
    'كلاسيكية ولمعان': 'Classic & Gloss',
    'مظاهر حيّة': 'Animated Themes',
    'ثيمات مميّزة بتأثيرات وألوان خاصة': 'Featured themes with custom effects & finishes',
    'لا توجد ثيمات مطابقة': 'No matching themes',
    'تولقار أوبسيديان': 'TOLQAR Obsidian',
    'تولقار زجاجي': 'TOLQAR Glass',
    'تولقار فضي': 'TOLQAR Silver',
    'تولقار كربون': 'TOLQAR Carbon',
    'تيتانيوم': 'Titanium',
    'تيتانيوم أزرق': 'Blue Titanium',
    'موكا ليلي': 'Night Mocha',
    'داكن': 'Dark',
    'فاتح': 'Light',
    'صحراوي': 'Desert',
    'زمردي': 'Emerald',
    'بنفسجي': 'Violet',
    'محيط': 'Ocean',
    'أورورا': 'Aurora',
    'نيون': 'Neon',
    'ياقوتي': 'Ruby',
    'ذهبي': 'Gold',
    'ذهب ملكي': 'Royal Gold',
    'وردي': 'Rose',
    'نعناعي': 'Mint',
    'رمادي': 'Graphite',
    'غروب': 'Sunset',
    'غسق': 'Dusk',
    'منتصف الليل': 'Midnight',
    'جليد': 'Ice',
    'بحر عميق': 'Deep Sea',
    'غابة': 'Forest',
    'كثبان': 'Dunes',
    'كوفي': 'Coffee',
    'كربون': 'Carbon',
    'ألماس': 'Diamond',
    'نجوم الليل': 'Starry Night',
    'زجاج جليدي': 'Frosted Ice',
    'زجاج ذهبي': 'Golden Glass',
    'زجاج زمردي': 'Emerald Glass',
    'زجاج بنفسجي': 'Amethyst Glass',
    'زخرفة إسلامية': 'Islamic Geometry',
    'موجة': 'Wave',
    'مويجات': 'Ripples',
    'وهج': 'Glow',
    'شبكة': 'Grid',

    // Appearance & Language Card
    'مظهر التطبيق': 'App Appearance',
    'ليلي': 'Dark',
    'نهاري': 'Light',
    'واجهة داكنة دائماً.': 'Always dark interface.',
    'واجهة فاتحة دائماً.': 'Always light interface.',
    'الشكل الزجاجي': 'Glassmorphism',
    'أسطح شفافة وتوهج ناعم. أوقفه إن كان جهازك بطيئاً.': 'Translucent surfaces and soft glow. Disable on slower devices.',
    'لغة التطبيق': 'App Language',
    'تلقائي (لغة النظام)': 'Auto (System)',
    'العربية والإنجليزية': 'Arabic & English',
    'اللغة الحالية لواجهة التطبيق': 'Current interface language',
    'لغة الواجهة': 'Interface Language',
    'يتبع لغة الهاتف تلقائياً': 'Follows your device language automatically',
    'واجهة عربية بالكامل (من اليمين لليسار)': 'Full Arabic interface (RTL)',
    'واجهة إنجليزية بالكامل (من اليسار لليمين)': 'Full English interface (LTR)',
    'هذا الخيار يغيّر لغة واجهة التطبيق ولوحة المفاتيح والترجمة العائمة والملء التلقائي فورياً.': 'Changes the language of the app, keyboard panels, floating translator, and autofill instantly.',
    'ابحث في الإعدادات…': 'Search settings…',

    // Features Tab & Sections
    'المظهر والتصميم': 'Appearance & Design',
    'هوية الكيبورد البصرية: ثيمات، أبعاد المفاتيح، وتوزيع الشريطين.': 'Keyboard visual identity: themes, key sizing, and toolbar layout.',
    'تخصيص الكيبورد': 'Customize Keyboard',
    'ألوان المفاتيح والخط وترتيب الأزرار': 'Key colors, font, and key layout',
    'ترتيب الأشرطة': 'Toolbar Layout',
    'ترتيب أزرار الشريطين': 'Arrange Toolbar Buttons',
    'رتّب أزرار الشريطين بالسحب وأخفِ ما لا تحتاجه': 'Drag to reorder toolbar rows and hide unused buttons',
    'سحب الأزرار وإخفاء ما لا تحتاجه': 'Drag buttons and hide what you don\'t need',
    'محرّك الكتابة': 'Typing Engine',
    'الطبقة الأساسية للكتابة: تنبؤ وتصحيح ومعالجة محلية دون إنترنت.': 'Core typing engine: offline prediction, autocorrect, and local processing.',
    'الكتابة والاقتراحات': 'Typing & Suggestions',
    'توقّع الكلمة التالية، تصحيح تلقائي، قاموس شخصي': 'Next-word prediction, autocorrect, personal dictionary',
    'اللغات والكتابة': 'Languages & Input',
    'معاينة الحرف وشكل الأرقام': 'Key popup preview and number format',
    'الأرقام، تكبير الحرف، وشريط الأدوات': 'Numbers, key preview, and toolbar',
    'الإنتاجية والاختصارات': 'Productivity & Shortcuts',
    'اختصر الوقت: توسيع نصوص، عبارات جاهزة، وترجمة فورية.': 'Save time with text expansion, quick phrases, and instant translation.',
    'الاختصارات': 'Text Shortcuts',
    'اختصاراتك': 'Your Shortcuts',
    'حوّل اختصاراً قصيراً إلى نص أو رابط أو رقم كامل': 'Expand a short trigger into a full phrase, link, or snippet',
    'العبارات السريعة': 'Quick Phrases',
    'أذكار، تحيات، ردود أعمال… أضف وعدّل ورتّب': 'Greetings, replies, templates… add, edit, and organize',
    'الترجمة': 'Translation',
    'انسخ وترجم': 'Copy to Translate',
    'ترجمة فورية لأي نص تنسخه مع كشف تلقائي للغة': 'Instant translation for copied text with auto language detection',
    'ترجمة فورية من أي تطبيق': 'Instant translation from any app',
    'الإدخال الصوتي': 'Voice Typing',
    'إملاء بمفتاح مخصص ولغة قابلة للاختيار': 'Dictation with a dedicated mic key and selectable language',
    'البيانات داخل الكيبورد': 'On-Device Keyboard Data',
    'سجل الحافظة وكلمات المرور، تعملان من داخل لوحة المفاتيح وتبقيان على جهازك.': 'Clipboard history and password vault — accessible from the keyboard and stored locally.',
    'الحافظة': 'Clipboard',
    'سجل الحافظة': 'Clipboard History',
    'سجل النسخ بتبويبات وتثبيت وحذف تلقائي': 'Organized clipboard with tabs, pinning, and auto-cleanup',
    'كلمات المرور': 'Passwords',
    'حساباتك وبطاقاتك والآيبان وملاحظاتك… تكتبها ببصمة': 'Accounts, cards, IBANs & notes — autofill with biometrics',
    'حساباتك وبطاقاتك والآيبان والهويات والعناوين… تكتبها ببصمة': 'Accounts, cards, IBANs, IDs & addresses — type with biometrics',
    'حساباتك وبطاقاتك والآيبان وملاحظاتك… تكتبها ببصمة، وتُعبّأ تلقائياً في المواقع والتطبيقات': 'Accounts, cards, IBANs & notes — biometric autofill across apps & websites',
    'التعبير والملصقات': 'Expression & Stickers',
    'استوديو الملصقات': 'Sticker Studio',
    'ملصقات من صورك وفيديوهاتك وكلماتك، مع مكتبة «ملصقاتي»': 'Create stickers from photos, videos & text with your My Stickers library',
    'اصنع ملصقاتك الخاصة من صورك وكلماتك، وأرسلها للمحادثة من الكيبورد بلمسة.': 'Create custom stickers from photos or text and send them right from the keyboard.',
    'السحب واللمس والاهتزاز': 'Gestures, Sound & Haptics',
    'إيماءات الكتابة، وردّ فعل الضغط: أنماط صوتية لكل مفتاح واهتزاز ذكي.': 'Typing gestures and tactile feedback: per-key sounds and adaptive haptics.',
    'الإيماءات': 'Gestures',
    'الكتابة بالسحب، تحريك المؤشر، الحذف بالسحب': 'Glide typing, spacebar cursor, swipe-to-delete',
    'الاهتزاز والصوت': 'Sound & Haptics',
    'سبعة أنماط صوتية واقعية لكل مفتاح، واهتزاز ذكي مستقل': 'Seven realistic sound profiles per key and adaptive haptic feedback',
    'شدة الاهتزاز وأنماط الصوت لكل مفتاح': 'Vibration intensity and sound style per key',

    // More Tab
    'التطبيق': 'App',
    'ما الجديد': 'What\'s New',
    'أهم الإضافات في آخر تحديث': 'Highlights from the latest update',
    'البيانات والخصوصية': 'Data & Privacy',
    'الخصوصية والأمان': 'Privacy & Security',
    'التعلّم، وضع الخصوصية، مسح البيانات': 'Learning, incognito mode, clear data',
    'النسخ الاحتياطي والمزامنة': 'Backup & Sync',
    'حساب Google Drive، نسخ تلقائي، تصدير واستيراد وإعادة تعيين': 'Google Drive sync, auto-backup, export, import & reset',
    'الدعم': 'Support',
    'المساعدة والدعم': 'Help & Support',
    'الأسئلة الشائعة وحل المشكلات': 'FAQ & troubleshooting',
    'شارك التطبيق': 'Share App',
    'شارك كيبورد تولقار برو': 'Share TOLQAR Keyboard Pro',
    'أرسل كيبورد تولقار برو لأصدقائك': 'Send TOLQAR Keyboard Pro to your friends',
    'حول التطبيق': 'About',
    'الإصدار، التواصل، التراخيص': 'Version, contact, and open-source licenses',

    // Look / Appearance Editor
    'الثيم الحالي': 'Current Theme',
    'تغيير الثيم': 'Change Theme',
    'الواجهة': 'Interface',
    'الخلفية والزجاج': 'Background & Glass',
    'شكل الأزرار': 'Key Shape',
    'الإحساس عند الضغط': 'Press Feel',
    'الحروف': 'Letters',
    'الكيبورد': 'Keyboard',
    'الشريط': 'Toolbar',
    'الأبعاد': 'Dimensions',
    'الأزرار': 'Keys',
    'الخلفية': 'Background',
    'الخط': 'Font',
    'خط الكيبورد': 'Keyboard Font',
    'خط النظام': 'System Font',
    'حجم الخط': 'Font Size',
    'حجم الحرف': 'Letter Size',
    'لون الحروف': 'Letter Color',
    'ارتفاع المفاتيح': 'Key Height',
    'ارتفاع المفاتيح في الوضع الأفقي': 'Landscape Key Height',
    'عرض الكيبورد': 'Keyboard Width',
    'عرض الكيبورد كاملاً': 'Full Keyboard Width',
    'موضع الكيبورد': 'Keyboard Position',
    'الموضع يظهر أثره لما يكون عرض الكيبورد أقل من 100٪.': 'Position applies when keyboard width is under 100%.',
    'مسافة من أسفل الشاشة': 'Bottom Margin',
    'المسافة بين الأزرار': 'Horizontal Key Gap',
    'المسافة بين الصفوف': 'Vertical Row Gap',
    'انحناء الزوايا': 'Key Corner Radius',
    'شفافية الأزرار': 'Key Opacity',
    '100٪ = معتمة، قلّلها لمظهر زجاجي': '100% = opaque; lower for a glass look',
    'إطار حول الأزرار': 'Key Borders',
    'حدّ رفيع بلون الخط': 'Subtle border matching text color',
    'أزرار ثلاثية الأبعاد': '3D Key Depth',
    'حافة سفلية وإضاءة علوية': 'Bottom bevel and top highlight',
    'توهّج': 'Glow',
    'توهّج الأزرار': 'Key Glow',
    'حركة الضغط': 'Key Press Animation',
    'تحريك المظاهر الحيّة': 'Animate Live Themes',
    'حجم الشريط': 'Toolbar Size',
    'وضع الشريط': 'Toolbar Mode',
    'يتبدّل مع الاقتراحات': 'Auto-switch with suggestions',
    'الصفان ظاهران دائماً': 'Always show both rows',
    'الاقتراحات ثابتة': 'Always show suggestions',
    'الاقتراحات فقط': 'Suggestions only',
    'يسار': 'Left',
    'وسط': 'Center',
    'يمين': 'Right',
    'أعلى': 'Top',
    'أسفل': 'Bottom',
    'صورة خلفية للكيبورد': 'Keyboard Background Image',
    'اختيار صورة': 'Choose Image',
    'تغيير الصورة': 'Change Image',
    'اختيار صورة مع الضبابية والتعتيم والموضع': 'Pick an image with blur, dim, and crop controls',
    'ألوان للنهار وألوان لليل': 'Separate Day & Night Colors',
    'مطفأ: نفس الألوان في الوضعين': 'Off: same colors in both modes',
    'معاينة: النهار': 'Preview: Day',
    'معاينة: الليل': 'Preview: Night',
    'ابدأ من تصميم جاهز (ثيمات تولقار)': 'Start from a Preset (TOLQAR Themes)',
    'ابدأ من ثيم': 'Start from Theme',
    'رتّب أزرار الكيبورد كما تحب': 'Customize Keyboard Layout',
    'ترتيب خاص بهذا الثيم': 'Custom Layout for This Theme',
    'إرجاع الترتيب الأساسي': 'Reset Default Layout',
    'إرجاع كل الترتيب': 'Reset All Layouts',
    'إرجاع هذا الصف': 'Reset This Row',
    'الصف 1': 'Row 1',
    'الصف 2': 'Row 2',
    'الصف 3': 'Row 3',
    'كل الصف': 'Entire Row',
    'كل الأزرار': 'All Keys',
    'أزرار خاصة': 'Special Keys',
    'عرض كل صف': 'Row Width',
    'صغّر أي صف ليصير أضيق ويتوسّط. 100٪ = عرض كامل.': 'Shrink a row to center it. 100% = full width.',
    'ارتفاع كل صف من الكيبورد. 100٪ هو الارتفاع الأساسي.': 'Height of each keyboard row. 100% is default.',
    'إضافة زر جديد إلى هذا الصف': 'Add New Key to This Row',
    'حرف أو رمز أو كلمة، مثل: .com': 'Letter, symbol, or text (e.g. .com)',
    'اسم الزر (اختياري، يظهر على الزر)': 'Key label (optional, shown on key)',
    'مسافة جانبية للزر': 'Side Key Margin',
    'مسافة إضافية على جانبي الزر': 'Extra horizontal spacing around the key',
    'الضغط المطوّل: الأحرف المعتادة': 'Long-Press Characters',
    'مثال: ي ى ئ': 'Example: é è ê',
    'اضغط على زر لتعديله أو حذفه، أو اضغطه في المعاينة.': 'Tap any key to edit or remove it, or tap it in the preview.',
    'العرض والمسافة الجانبية يطبّقان على اختيارك أعلاه. العرض نسبي داخل الصف: كبّر الحروف وصغّر غيرها.': 'Width and side margin apply to your selection above. Width is relative within the row.',
    'أول ما في القائمة يظهر صغيراً على الزر. افصل بينها بمسافة، أو اتركه فارغاً للأحرف الافتراضية.': 'The first item appears as the key hint. Separate with spaces, or leave empty for defaults.',
    'تم حفظ الثيم وتطبيقه': 'Theme saved and applied',
    'تم تطبيق الثيم على الكيبورد': 'Theme applied to keyboard',
    'تم حذف الثيم': 'Theme deleted',
    'تم تلوين الثيم من الصورة': 'Theme colors extracted from image',
    'تمت إضافة الصورة': 'Image added',
    'وصلت للحد الأقصى 12 ثيماً': 'Maximum of 12 custom themes reached',
    'هل أنت متأكد من حذف هذا الثيم؟': 'Are you sure you want to delete this theme?',
    'هل أنت متأكد من حذف هذا الزر؟': 'Are you sure you want to delete this key?',
    'الصف ممتلئ': 'Row is full',
    'الزر موجود': 'Key already exists',
    '0 = الأزرار ملتصقة، 5 = الأساسي': '0 = touching keys, 5 = default',
    '0 = ملتصقة، 5 = الأساسي': '0 = touching, 5 = default',
    '80 = العرض الأساسي': '80 = default width',
    '9 = الأساسي': '9 = default',

    // Toolbar Editor
    'الشريط الأول': 'Top Toolbar Row',
    'الشريط الثاني': 'Second Toolbar Row',
    'الأزرار المخفية': 'Hidden Buttons',
    '(الأعلى)': '(Top)',
    '(تحت الأول)': '(Below Top)',
    'الترتيب الافتراضي': 'Default Order',
    'الترتيب الأساسي': 'Default Layout',
    'الترتيب المختصر': 'Compact Layout',
    'أهم الأزرار فقط': 'Essentials Only',
    'ترتيب التحرير': 'Editing Layout',
    'نسخ ولصق وأدوات النص': 'Copy, paste & text tools',
    'تكرار الأزرار بين الشريطين': 'Duplicate Buttons Across Rows',
    'أضف نسخة من أي زر (مثل الحافظة) إلى الشريط الآخر ليظهر في الشريطين معاً بنقرة واحدة.': 'Add a copy of any button (like Clipboard) to the other row for instant access.',
    '+ للشريط 1': '+ Row 1',
    '+ للشريط 2': '+ Row 2',
    'في الشريطين': 'In Both Rows',
    'موجود في الشريط الأول': 'In Row 1',
    'موجود في الشريط الثاني': 'In Row 2',
    'موجود في الشريطين': 'In Both Rows',
    'مخفي حالياً': 'Currently Hidden',
    'مخفي — اختر شريطاً لإضافته': 'Hidden — choose a row to add',
    'إظهار في الشريط الأول': 'Show in Row 1',
    'إظهار في الشريط الثاني': 'Show in Row 2',
    'إخفاء الزر': 'Hide Button',
    'إظهار': 'Show',
    'إخفاء': 'Hide',
    'لا توجد أزرار مخفية': 'No hidden buttons',
    'اسحب الأزرار إلى هنا': 'Drag buttons here',
    'اسحب الزر إلى المكان الذي تريد': 'Drag the button where you want it',
    'الشريط الأول ممتلئ (الحد الأقصى 10 أزرار)': 'Row 1 is full (max 10 buttons)',
    'الشريط الثاني ممتلئ (الحد الأقصى 10 أزرار)': 'Row 2 is full (max 10 buttons)',
    'تم إرجاع الترتيب الأساسي': 'Default layout restored',
    'تمت إزالة النسخة المكررة من الشريط الثاني': 'Duplicate removed from Row 2',
    'لا يوجد زر لغة في الشريطين، لذلك سيظهر مفتاح اللغة (رمز الكرة الأرضية) تلقائياً في الصف السفلي لتبديل اللغة.': 'No language button in the toolbar, so the globe key will appear automatically in the bottom row.',
    'اضغط على أي زر وحرّكه: غيّر ترتيبه داخل الشريط، أو انقله إلى الشريط الآخر، أو أفلته في «الأزرار المخفية» لإخفائه. يُحفظ تلقائياً ويظهر في الكيبورد عند فتحه.': 'Touch and drag any button to reorder it, move it to the other row, or drop it into Hidden Buttons. Changes save automatically.',

    // Typing, Suggestions & Dictionary
    'اقتراحات الكلمات': 'Word Suggestions',
    'الاقتراحات': 'Suggestions',
    'إظهار شريط الاقتراحات': 'Show Suggestion Bar',
    'عند الإيقاف يبقى شريط الأدوات ولا تظهر الاقتراحات': 'When off, the toolbar remains visible without suggestions',
    'توقّع الكلمة التالية': 'Next-Word Prediction',
    'يتعلّم من أزواج الكلمات التي تكتبها': 'Learns from word pairs you type',
    'تعلّم الكلمات': 'Learn Typed Words',
    'يحفظ الكلمات المتكررة على جهازك لتحسين الاقتراحات': 'Saves frequent words locally to improve predictions',
    'يحفظ كلماتك المتكررة على جهازك فقط': 'Saves your frequent words on this device only',
    'إكمال الكلمة أثناء الكتابة': 'Inline Word Completion',
    'التصحيح التلقائي': 'Autocorrect',
    'التصحيح والتنسيق': 'Correction & Formatting',
    'يصحّح أخطاء شائعة عند المسافة، مثل «انشالله»': 'Fixes common typos on space',
    'اقتراح الرموز التعبيرية': 'Emoji Suggestions',
    'عربيزي ← عربي': 'Arabizi → Arabic',
    'في لوحة الإنجليزي: اكتب مثل «shlonk» أو «3ad» ويقترح الكلمة بالعربي': 'On English layout, type Arabizi like "shlonk" to get Arabic suggestions',
    'الأحرف الكبيرة تلقائياً': 'Auto-Capitalization',
    'للإنجليزية في بداية الجمل': 'Capitalize the first letter of English sentences',
    'نقطة بمسافتين': 'Double-Space Period',
    'مسافتان متتاليتان تضيفان نقطة': 'Double-tap spacebar to insert a period',
    'مسافتان = نقطة': 'Double-Space Period',
    'قاموسي الشخصي': 'Personal Dictionary',
    'إضافة كلمة': 'Add Word',
    'أضف كلمة (اسم، مصطلح، علامة تجارية…)': 'Add a word (name, term, brand…)',
    'كلمات قاموسك تظهر في الاقتراحات أولاً، وتُستخدم أيضاً في الكتابة بالسحب.': 'Your dictionary words appear first in suggestions and glide typing.',
    'لا توجد كلمات بعد': 'No words added yet',
    'الكلمة موجودة': 'Word already exists',
    'أضف كلمة واحدة فقط (حتى 30 حرفاً)': 'Enter a single word (up to 30 characters)',
    'اكتب كلمة من حرفين على الأقل': 'Enter at least 2 characters',
    'هل أنت متأكد من حذف هذه الكلمة؟': 'Are you sure you want to delete this word?',
    'صف الأرقام فوق الحروف': 'Number Row Above Letters',
    'صف الأرقام': 'Number Row',
    'يضيف صفاً للأرقام أعلى لوحة الحروف': 'Adds a dedicated number row above the letters',
    'معاينة الحرف': 'Key Popup Preview',
    'تكبير الحرف عند الضغط': 'Popup on Keypress',
    'فقاعة الحرف': 'Key Preview',
    'يظهر الحرف مكبّراً فوق المفتاح أثناء الكتابة': 'Shows an enlarged preview bubble when pressing a key',
    'شكل الأرقام': 'Digit Style',
    'أرقام إنجليزية': 'Western Digits (123)',
    'أرقام عربية': 'Arabic Digits (١٢٣)',
    'حرف الكاف «ڪ» بالضغطة': 'Swash Kaf (ڪ) on Tap',
    'الضغطة العادية تكتب «ڪ»، والضغط المطوّل يفتح النافذة وعليها «ك» محدّدة (ثم «گ»)': 'Tap inserts «ڪ»; long-press offers «ك» and «گ»',
    'التطويل بمفتاح إنتر': 'Kashida Elongation on Enter',
    'الضغط المطوّل على إنتر في العربية يضيف «ـ» لتطويل الكلمة، مثل «اســـلام»': 'Long-press Enter in Arabic to insert tatweel elongation (ـ)',
    'اليد الواحدة': 'One-Handed Mode',
    'وضع اليد الواحدة:': 'One-Handed Mode:',
    'وضع اليد الواحدة: متوقف': 'One-Handed Mode: Off',
    'عرض كامل': 'Full Width',
    'تبديل الجهة': 'Switch Side',

    // Gestures
    'الكتابة بالسحب': 'Glide Typing',
    'اسحب عبر الحروف دون رفع إصبعك': 'Swipe across letters without lifting your finger',
    'إظهار أثر السحب': 'Show Glide Trail',
    'الحساسية': 'Sensitivity',
    'قلّل حساسية الكتابة بالسحب إن حسبت اللمسات العادية سحباً.': 'Lower glide sensitivity if normal taps trigger swipes.',
    'تحريك المؤشر': 'Cursor Control',
    'تحريك المؤشر بمفتاح المسافة': 'Spacebar Cursor Control',
    'اسحب يميناً أو يساراً على المسافة': 'Swipe left or right on the spacebar to move the cursor',
    'سرعة المؤشر': 'Cursor Speed',
    'الحذف بالسحب': 'Swipe to Delete',
    'حذف كلمة': 'Delete Word',
    'اسحب من مفتاح الحذف باتجاه بداية النص لحذف كلمة كاملة بكل مسافة': 'Swipe from Backspace to delete whole words',
    'في العربية اسحب لليمين، وفي الإنجليزية لليسار. الضغط المطوّل يبقى حذفاً بالحرف كما هو.': 'Swipe right in Arabic or left in English. Long-press still deletes character by character.',

    // Sound & Haptics
    'الصوت': 'Sound',
    'صوت النقر': 'Keypress Sound',
    'أصوات لوحة المفاتيح': 'Keyboard Sounds',
    'تشغيل أو إيقاف كل الأصوات': 'Turn all keyboard sounds on or off',
    'النمط الصوتي العام': 'Global Sound Profile',
    'اختر صوت الكتابة': 'Choose Typing Sound',
    'اضغط على أي بطاقة للاستماع واختيار النمط.': 'Tap any card to preview and select a sound profile.',
    'مستوى الصوت': 'Sound Volume',
    'صوت كل مفتاح': 'Per-Key Sound',
    'اتباع العام': 'Follow Global',
    'كلاسيك': 'Classic',
    'صوت لوحة مفاتيح كلاسيكي واضح ومريح': 'Crisp, balanced classic keyboard click',
    'حديث': 'Modern',
    'نقرة نظام حديثة ناعمة ومتوازنة': 'Smooth, balanced modern system tap',
    'ناعم': 'Soft',
    'نقرة خفيفة ومريحة للكتابة الطويلة': 'Gentle, cushiony tap for long typing sessions',
    'واضح': 'Crisp',
    'نقرة دقيقة وسريعة بطابع حادّ': 'Sharp, precise tactile click',
    'عميق': 'Deep',
    'صوت دافئ وعميق يشبه الكيبوردات المخصصة': 'Warm, deep thock inspired by custom boards',
    'ميكانيكي': 'Mechanical',
    'تكة كيبورد ميكانيكي واضحة بلمستين': 'Distinct dual-click mechanical switch sound',
    'هادئ': 'Quiet',
    'صوت خافت جداً للكتابة الليلية والهدوء': 'Ultra-quiet tap for late-night typing',
    'الاهتزاز': 'Haptics',
    'الاهتزاز الذكي': 'Smart Haptics',
    'اهتزاز مستقل يتكيّف مع سرعة كتابتك ونوع كل مفتاح': 'Independent haptic feedback adapting to speed and key type',
    'نمط الاهتزاز': 'Haptic Style',
    'شدة الاهتزاز': 'Vibration Intensity',
    'مدة النبضة': 'Pulse Duration',
    'التكيّف مع سرعة الكتابة': 'Adapt to Typing Speed',
    'يخفّف النبضة عند الكتابة السريعة ويكمّلها عند البطيئة': 'Lighter pulses during fast typing, fuller feedback when slower',
    'اهتزاز الإيماءات': 'Gesture Haptics',
    'اهتزاز اللمسات الخاصة': 'Special Touch Haptics',
    'المفاتيح التي تهتز': 'Keys with Haptics',
    'خفيف': 'Light',
    'متوازن': 'Balanced',
    'قوي': 'Strong',
    'زر الإدخال': 'Enter Key',
    'الحذف': 'Backspace',
    'صوتك… وإحساسك بأسلوبك': 'Your Sound. Your Feel.',
    'اختر طابعاً صوتياً لكل مفتاح، وفعّل اهتزازاً ذكياً يتكيّف مع طريقة كتابتك.': 'Pick a sound profile for each key type and enable adaptive haptics.',
    'تُحفظ الاختيارات على جهازك. شدة الاهتزاز تعتمد على عتاد الهاتف، وبعض الأجهزة لا تدعم التحكم بالشدة.': 'Saved locally. Vibration intensity depends on device hardware.',

    // Shortcuts & Phrases
    'تفعيل الاختصارات': 'Enable Shortcuts',
    'التوسيع عند المسافة': 'Expand on Space',
    'عند التعطيل تبقى المسافة عادية، ويُدرج الاختصار بالضغط على الاقتراح فقط': 'When off, tap the suggestion to expand instead of Space',
    'إظهار الاختصار كاقتراح في شريط الاقتراحات': 'Show shortcut in suggestion bar',
    'إضافة اختصار': 'Add Shortcut',
    'تعديل اختصار': 'Edit Shortcut',
    'تعديل الاختصار': 'Edit Shortcut',
    'الاختصار': 'Shortcut',
    'الاختصار — كلمة واحدة (مثال: ايميل)': 'Shortcut — single word (e.g. myemail)',
    'مثال: ايميل': 'e.g. myemail',
    'اكتب الاختصار': 'Enter shortcut',
    'اكتب النص الكامل': 'Enter full text',
    'النص الكامل': 'Full Text',
    'النص الذي يحلّ محلّه': 'Replacement text',
    'المحتوى الكامل (حتى 2000 حرف)': 'Full content (up to 2,000 chars)',
    'لا توجد اختصارات بعد': 'No shortcuts yet',
    'الاختصار كلمة واحدة بدون مسافات': 'Shortcut must be a single word without spaces',
    'اكتب الاختصار والمحتوى': 'Enter both shortcut and replacement text',
    'هذا الاختصار موجود، عدّله من القائمة': 'Shortcut already exists — edit it from the list',
    'هذا الاختصار موجود مسبقاً': 'This shortcut already exists',
    'هل أنت متأكد من حذف هذا الاختصار؟': 'Are you sure you want to delete this shortcut?',
    'وصلت للحد الأقصى (100 اختصار)': 'Maximum limit reached (100 shortcuts)',
    'وصلت للحد الأقصى (100)': 'Maximum limit reached (100)',
    'وصلت للحد الأقصى (300)': 'Maximum limit reached (300)',
    'وصلت للحد الأقصى (40 تصنيف)': 'Maximum limit reached (40 categories)',
    '+ تصنيف': '+ Category',
    'التصنيف': 'Category',
    'التصنيفات': 'Categories',
    'إضافة عبارة': 'Add Phrase',
    'تعديل عبارة': 'Edit Phrase',
    'اكتب العبارة التي تتكرر عليك…': 'Enter a phrase you use often…',
    'اكتب العبارة أولاً': 'Enter a phrase first',
    'استعادة العبارات الافتراضية': 'Restore Default Phrases',
    'تمت استعادة العبارات الافتراضية': 'Default phrases restored',
    'حذف التصنيف': 'Delete Category',
    'تم حذف التصنيف': 'Category deleted',
    'اسم التصنيف (مثال: عملاء، عائلة)': 'Category name (e.g. Work, Family)',
    'اكتب اسم التصنيف': 'Enter category name',
    'هذا التصنيف موجود': 'Category already exists',
    'لازم يبقى تصنيف واحد على الأقل': 'At least one category must remain',
    'التصنيف ممتلئ (60 عبارة)': 'Category is full (60 phrases)',
    'لا توجد عبارات في هذا التصنيف بعد': 'No phrases in this category yet',
    'هل أنت متأكد من حذف هذه العبارة؟': 'Are you sure you want to delete this phrase?',
    'عباراتك تظهر في زر العبارات بالكيبورد. أضف وعدّل ورتّب في أي تصنيف، وأنشئ تصنيفاتك الخاصة.': 'Your phrases appear in the keyboard\'s Phrases panel. Add, edit, and organize into custom categories.',
    'عبارات وأذكار': 'Phrases & Templates',
    'أذكار': 'Athkar',
    'آيات': 'Verses',
    'تحيات': 'Greetings',
    'أعمال': 'Business',
    'مناسبات': 'Occasions',
    'سريعة': 'Quick',
    'عبارات': 'Phrases',
    'أضف عباراتك': 'Add your phrases',

    // Translation & Floating Overlay
    'ترجمة': 'Translate',
    'ترجمه': 'Translate',
    'ترجمة تولقار': 'TOLQAR Translate',
    'النص الأصلي': 'Source Text',
    'الترجمة إلى': 'Translate to',
    'الكشف عن اللغة…': 'Detecting language…',
    'اللغة المكتشفة:': 'Detected:',
    'اللغة المكتشفة: English': 'Detected: English',
    'جاري الترجمة…': 'Translating…',
    'تمت الترجمة': 'Translated',
    'تعذّرت الترجمة': 'Translation failed',
    'لا توجد ترجمة بعد': 'No translation yet',
    'تم نسخ الترجمة': 'Translation copied',
    'تم الإدراج': 'Inserted',
    'تم الإدراج في الحقل': 'Inserted into field',
    'تلقائي (للعربية، والعربي للإنجليزية)': 'Auto (to Arabic; Arabic → English)',
    'زر «ترجمه» في شريط الكيبورد': 'Translate Chip in Keyboard',
    'يظهر عند النسخ أو التحديد أثناء الكتابة': 'Appears when you copy or select text while typing',
    'الزر العائم فوق التطبيقات': 'Floating Translate Button',
    'يظهر عند نسخ نص في أي تطبيق': 'Appears when you copy text in any app',
    'يلزم إذن «الظهور فوق التطبيقات»': 'Requires "Display over other apps" permission',
    'منح الإذن': 'Grant Permission',
    'اضغط، فعّل الإذن لتولقار، ثم ارجع': 'Tap, enable permission for TOLQAR, then return',
    'فعّل «السماح بالظهور فوق التطبيقات» لتولقار ثم ارجع': 'Enable "Display over other apps" for TOLQAR, then return',
    'مكان الزر وحجمه': 'Button Position & Size',
    'الجانب': 'Side',
    'الارتفاع على الشاشة': 'Screen Height',
    'حجم الزر': 'Button Size',
    'مدة بقاء الزر': 'Auto-Hide Delay',
    'أظهر الزر الحقيقي الآن على الشاشة': 'Show Live Floating Button Now',
    'جرّبه الآن': 'Try It Now',
    'جرّبها بنفسك': 'Try It Yourself',
    'معاينة مباشرة: غيّر وشوف النتيجة': 'Live Preview: adjust and see changes instantly',
    '1 انسخ': '1 Copy',
    '2 اضغط الزر': '2 Tap Button',
    '3 النتيجة': '3 Result',
    'اضغط «نسخ» في شريط التحديد': 'Tap "Copy" in the selection menu',
    'ظهر الزر فوق الشاشة بإعداداتك، اضغطه أو اسحبه': 'Floating button shown — tap or drag it',
    'ظهر زر «ترجمه» في المكان الذي اخترته. اضغطه!': 'Translate button appeared in your chosen spot. Tap it!',
    'غيّر اللغة من القائمة، ثم انسخ الترجمة أو أدرجها في الحقل': 'Switch target language, then copy or insert the translation',
    'تم النسخ، انتظر ظهور زر الترجمة': 'Copied — wait for the translate button',
    'تقدر أيضاً تسحب الزر الحقيقي فوق أي تطبيق، ويحفظ مكانه الجديد تلقائياً.': 'You can also drag the live button over any app — its new position saves automatically.',
    'انسخ نصاً في واتساب أو تويتر أو المتصفح، فيظهر زر «ترجمه» تضغطه لتفتح الترجمة. لا يُرسل شيء قبل أن تضغط.': 'Copy text in WhatsApp, X, or any browser — a floating Translate button appears. Nothing is sent until you tap it.',
    'اكتب نصاً أولاً ثم اضغط ترجمة': 'Type some text first, then tap Translate',
    'الترجمة غير متاحة في حقول كلمة السر': 'Translation is disabled in password fields',
    'تعذّر عرض الزر': 'Could not display floating button',

    // Voice Dictation
    'لغة الإملاء': 'Dictation Language',
    'تلقائي (حسب لغة الكيبورد)': 'Auto (follow keyboard language)',
    'إظهار مفتاح الميكروفون': 'Show Microphone Key',
    'بجانب مفتاح الفاصلة في الكيبورد': 'Next to the comma key on the keyboard',
    'مسافة بعد الإملاء': 'Space After Dictation',
    'تُضاف مسافة بعد النص المُملى': 'Automatically add a space after dictated text',
    'خدمة التعرف على الصوت': 'Speech Recognition Service',
    'التعرف على الصوت': 'Voice Recognition',
    'العربية — السعودية': 'Arabic — Saudi Arabia',
    'العربية — مصر': 'Arabic — Egypt',
    'العربية — الإمارات': 'Arabic — UAE',
    'العربية — الأردن': 'Arabic — Jordan',
    'جاري فتح الإملاء الصوتي…': 'Opening voice dictation…',
    'الإملاء الصوتي غير متاح في حقول كلمة السر': 'Voice typing is disabled in password fields',
    'الإملاء الصوتي يعمل على الجوال فقط': 'Voice typing works on mobile devices only',
    'الإملاء غير متاح أثناء التعديل': 'Voice typing is unavailable while editing',

    // Clipboard
    'تسجيل ما أنسخه': 'Record Copied Text',
    'يحفظ النصوص المنسوخة في تبويب «الحافظة» داخل الكيبورد. أوقفه إن لم ترد سجلاً': 'Saves copied text to the keyboard Clipboard tab. Turn off to disable history.',
    'ترتيب العناصر': 'Item Order',
    'الأحدث أولاً': 'Newest First',
    'الأقدم أولاً': 'Oldest First',
    'الحد الأقصى للعناصر': 'Maximum Items',
    'العناصر المثبّتة لا تُحسب ولا تُحذف': 'Pinned items don\'t count toward the limit and are never auto-deleted',
    'حذف القديم تلقائياً': 'Auto-Delete Old Items',
    'يحذف غير المثبّت بعد هذه المدة. الصفر يعني بلا حذف': 'Deletes unpinned items after this period. Set to 0 to keep forever.',
    'مثبّتة': 'Pinned',
    'روابط': 'Links',
    'أرقام': 'Numbers',
    'تثبيت': 'Pin',
    'إلغاء التثبيت': 'Unpin',
    'نقل إلى…': 'Move to…',
    'تعديل النص': 'Edit Text',
    'حذف الكل': 'Clear All',
    'انسخ نصاً وسيظهر هنا': 'Copy any text and it will appear here',
    'لا توجد عناصر مطابقة لهذا التصنيف': 'No items match this filter',
    'لا توجد عناصر في هذا التصنيف': 'No items in this category',
    'هل أنت متأكد من حذف كل الحافظة؟': 'Clear all unpinned clipboard items?',
    'هل أنت متأكد من حذف هذا العنصر؟': 'Delete this item?',
    'العناصر الجاهزة ستبقى': 'Built-in items will remain',
    'لا يوجد ما يُحذف': 'Nothing to delete',
    'تم الحذف': 'Deleted',
    'تم الحفظ': 'Saved',
    'تم النسخ': 'Copied',
    'تم النسخ إلى الحافظة': 'Copied to clipboard',
    'تم القص': 'Cut',
    'تمت الإضافة': 'Added',
    'تعذر النسخ': 'Copy failed',
    'تعذّر النسخ': 'Copy failed',
    'في الحافظة': 'In Clipboard',
    '«الرئيسية» من النظام ولا تُحذف': '"Main" is a system category and cannot be deleted',
    '«الرئيسية» من النظام ولا تُعدَّل': '"Main" is a system category and cannot be renamed',

    // Vault / Passwords
    'حسابات': 'Accounts',
    'بطاقات': 'Cards',
    'آيبان': 'IBAN',
    'هويات': 'IDs',
    'عناوين': 'Addresses',
    'ملاحظات': 'Notes',
    'فتح الخزنة': 'Unlock Vault',
    'قفل الخزنة': 'Lock Vault',
    'فتح المحفظة': 'Unlock Vault',
    'تم قفل الخزنة': 'Vault locked',
    'تم قفل المحفظة': 'Vault locked',
    'المحفظة غير متاحة': 'Vault unavailable',
    'انتهت مدة الفتح': 'Session expired',
    'انتهت مدة الفتح، افتح الخزنة من جديد': 'Session expired — unlock vault again',
    'افتح المحفظة ببصمتك أو رمز الهاتف الحالي': 'Unlock with your fingerprint, face, or device PIN',
    'لم يتم التحقق من هويتك': 'Identity verification failed',
    'لم يتم التحقق': 'Verification failed',
    'بحث في المحفظة': 'Search vault…',
    'عنصر جديد': 'New Item',
    'تعديل العنصر': 'Edit Item',
    'بيانات الحساب': 'Account Details',
    'بيانات الدخول': 'Login Details',
    'بيانات البطاقة': 'Card Details',
    'بيانات الهوية': 'ID Details',
    'اسم المستخدم أو البريد': 'Username or Email',
    'كلمة المرور': 'Password',
    'الموقع أو التطبيق (اختياري)': 'Website or App (optional)',
    'مفتاح 2FA (اختياري)': '2FA Secret Key (optional)',
    'مفتاح التحقق بخطوتين': '2FA Secret Key',
    'مفتاح التحقق بخطوتين غير صالح': 'Invalid 2FA key',
    'مفتاح التحقق غير صالح': 'Invalid verification key',
    'التحقق بخطوتين': 'Two-Factor Auth (2FA)',
    'ملاحظات (اختياري)': 'Notes (optional)',
    'تفاصيل إضافية (اختياري)': 'Additional details (optional)',
    'رقم البطاقة': 'Card Number',
    'رقم البطاقة غير صحيح.': 'Invalid card number.',
    'الاسم على البطاقة': 'Name on Card',
    'تاريخ الانتهاء': 'Expiry Date',
    'تاريخ الانتهاء (اختياري)': 'Expiry Date (optional)',
    'تاريخ الانتهاء بصيغة 08/28': 'Expiry date (MM/YY, e.g. 08/28)',
    'اسم البنك (اختياري)': 'Bank Name (optional)',
    'الآيبان أو رقم الحساب': 'IBAN or Account Number',
    'الآيبان غير صحيح.': 'Invalid IBAN.',
    'رقم الهوية أو الجواز': 'ID or Passport Number',
    'الجهة (اختياري)': 'Issuing Authority (optional)',
    'العنوان': 'Address',
    'العنوان (يُكتب بضغطة من الكيبورد)': 'Address (one-tap fill from keyboard)',
    'المدينة أو الدولة (اختياري)': 'City or Country (optional)',
    'النص السري': 'Secret Note',
    'توليد': 'Generate',
    'طول الكلمة المولّدة': 'Generated Length',
    'قوية': 'Strong',
    'جيدة': 'Good',
    'متوسطة': 'Medium',
    'ضعيفة': 'Weak',
    'ضعيفة جداً': 'Very Weak',
    'مكررة': 'Reused',
    'قديمة': 'Old',
    'منتهية': 'Expired',
    'بطاقات منتهية': 'Expired Cards',
    'فحص الأمان': 'Security Checkup',
    'كلمات مرورك قوية وغير مكررة.': 'Your passwords are strong and unique.',
    'بعض كلمات مرورك تحتاج تحسيناً. اضغط على التصنيف لعرضها وغيّرها.': 'Some passwords need attention. Tap a category to review and update them.',
    'أضف حساباتك ليفحص لك الضعيف والمكرر.': 'Add accounts to check for weak or reused passwords.',
    'الملء التلقائي للمواقع والتطبيقات': 'Autofill for Apps & Websites',
    'تفعيل الملء التلقائي': 'Enable Autofill',
    'فعّله مرة واحدة ليعبّي لك المعرّف وكلمة السر تلقائياً في أي تطبيق أو موقع بعد تأكيد بصمتك، ويحفظ لك الحسابات الجديدة.': 'Enable once to autofill logins across apps and websites with biometric verification.',
    'مفعّل. يقترح لك الحساب المناسب تلقائياً في التطبيقات والمتصفح، وتؤكّد ببصمتك قبل التعبئة. وبعد أي تسجيل دخول جديد يعرض عليك حفظه هنا.': 'Enabled. Suggests matching accounts in apps and browsers after biometric verification.',
    'فتح الموقع': 'Open Website',
    'لا يوجد رابط موقع': 'No website URL',
    'نسخ المعرّف': 'Copy Username',
    'نسخ السر': 'Copy Password',
    'نسخ رقم البطاقة': 'Copy Card Number',
    'نسخ الاسم': 'Copy Name',
    'نسخ التاريخ': 'Copy Date',
    'نسخ تاريخ الانتهاء': 'Copy Expiry Date',
    'نسخ الآيبان': 'Copy IBAN',
    'نسخ الرقم': 'Copy Number',
    'نسخ العنوان': 'Copy Address',
    'نسخ النص': 'Copy Text',
    'تم النسخ، يُمسح بعد 30 ثانية': 'Copied — clears in 30 seconds',
    'تم نسخ الرمز، يُمسح بعد 30 ثانية': 'Code copied — clears in 30 seconds',
    'تعبئة من كلمات المرور': 'Autofill from Passwords',
    'كتابة كلمة السر': 'Insert Password',
    'كتابة رمز التحقق': 'Insert 2FA Code',
    'كتابة الاسم على البطاقة': 'Insert Cardholder Name',
    'كتابة تاريخ الانتهاء': 'Insert Expiry Date',
    'حساب مناسب لهذا التطبيق': 'Matching account for this app',
    'حسابات مناسبة لهذا التطبيق': 'Matching accounts for this app',
    'لا توجد قيمة لهذا الحقل': 'No value for this field',
    'اكتب عنواناً للعنصر': 'Enter a title for this item',
    'أضف بيانات العنصر قبل الحفظ': 'Add item details before saving',
    'تعذّر الحفظ، افتح الخزنة من جديد': 'Save failed — unlock vault again',
    'لا شيء محفوظ بعد. أضف حساباتك وبطاقاتك والآيبان والهوية والعنوان لتكتبها بضغطة من الكيبورد.': 'Nothing saved yet. Add accounts, cards, IBANs, IDs, or addresses for one-tap typing.',
    'رمز الأمان (CVV) لا يُحفظ أبداً: تكتبه بنفسك عند كل دفع.': 'CVV security codes are never stored — enter them yourself at checkout.',
    'رمز الأمان CVV لا يُحفظ أبداً، تكتبه بنفسك عند كل دفع.': 'CVV security codes are never stored — enter them yourself at checkout.',
    'جهازك بلا قفل شاشة فلا يمكن التحقق من هويتك. فعّل قفل الشاشة من إعدادات الجهاز لحماية الخزنة.': 'No screen lock set on this device. Enable a screen lock in Android Settings to protect your vault.',
    'تعذّرت قراءة الخزنة على هذا الجهاز. قد يكون مفتاح التشفير تغيّر. يمكنك استعادة نسخة احتياطية مشفّرة من «النسخ الاحتياطي» وستُنشأ خزنة جديدة.': 'Could not read the vault on this device. You can restore an encrypted backup from Backup & Sync.',

    // Sticker Studio & Panel
    'الملصقات': 'Stickers',
    'ملصقات': 'Stickers',
    'ملصق': 'Sticker',
    'أنشئ ملصقاً جديداً': 'Create New Sticker',
    'ملصق من صورة': 'Photo Sticker',
    'ملصق من فيديو': 'Video Frame Sticker',
    'ملصق من نص': 'Text Sticker',
    'من صورة': 'From Photo',
    'من فيديو': 'From Video',
    'من نص': 'From Text',
    'صور': 'Photos',
    'فيديو': 'Video',
    'نصوص': 'Text',
    'الشكل': 'Shape',
    'دائرة': 'Circle',
    'مربع': 'Square',
    'مدوّر': 'Rounded',
    'قلب': 'Heart',
    'سداسي': 'Hexagon',
    'حر': 'Freeform',
    'اختر صورة أولاً': 'Choose a photo first',
    'اختر فيديو أولاً': 'Choose a video first',
    'اكتب كلمات الملصق أولاً': 'Enter sticker text first',
    'أُضيف إلى ملصقاتي': 'Added to My Stickers',
    'تم حذف الملصق': 'Sticker deleted',
    'تعذّر حفظ الملصق': 'Could not save sticker',
    'تعذّر قراءة الصورة': 'Could not read image',
    'تعذّر قراءة الصور': 'Could not read images',
    'تعذّر قراءة الفيديو': 'Could not read video',
    'تعذّرت المشاركة': 'Share failed',
    'افتح الاستوديو': 'Open Studio',
    'لا توجد ملصقات في هذا القسم': 'No stickers in this category',
    'الملصقات التي ترسلها تظهر هنا': 'Stickers you send will appear here',
    'اصنع ملصقاتك من صورك أو كلماتك في «استوديو الملصقات».': 'Create custom stickers from photos or text in Sticker Studio.',
    'تعذّر إرسال الملصق': 'Could not send sticker',
    'تم الإرسال': 'Sent',
    'هذا الحقل لا يستقبل الصور مباشرة: نُسخ الملصق، الصقه بضغطة مطوّلة': 'This app doesn\'t accept direct images — sticker copied; long-press to paste.',

    // Privacy & Backup
    'وضع الخصوصية': 'Incognito Mode',
    'يوقف الاقتراحات والتعلّم وسجل الحافظة وزر الترجمة التلقائي في كل مكان': 'Disables suggestions, learning, clipboard history, and auto-translate everywhere',
    'لا اقتراحات، لا تعلّم، لا حافظة، لا ترجمة، لا إملاء صوتي، ولا كتابة بالسحب.': 'No suggestions, learning, clipboard, translation, voice typing, or glide typing.',
    'الحماية التلقائية': 'Automatic Protection',
    'حقول كلمات المرور': 'Password Fields',
    'النصوص المنسوخة المعلَّمة حساسة (أندرويد 13+)': 'Sensitive Copied Text (Android 13+)',
    'التطبيقات التي تطلب «بدون تعلّم» (مثل التصفح الخفي)': 'Apps requesting no-learning mode (e.g. Incognito)',
    'لا تُحفظ في سجل الحافظة ولا يظهر لها زر الترجمة.': 'Never saved to clipboard history or shown for translation.',
    'تُحترم، فلا يُحفظ شيء مما تكتبه فيها.': 'Respected — nothing you type there is saved.',
    'ما نخزّنه وما لا نجمعه': 'What We Store & What We Don\'t',
    'بياناتك على هذا الجهاز': 'Your On-Device Data',
    'بياناتك': 'Your Data',
    'سياسة الخصوصية': 'Privacy Policy',
    'بلا إعلانات': 'Ad-Free',
    'تم مسح القاموس والاختصارات': 'Dictionary & shortcuts cleared',
    'سيُمسح عند فتح الكيبورد': 'Will be cleared next time keyboard opens',
    'النسخ الاحتياطي': 'Backup',
    'المزامنة': 'Sync',
    'أخذ نسخة احتياطية': 'Back Up Now',
    'النسخ الاحتياطي إلى Google Drive': 'Google Drive Backup',
    'متصل بحساب:': 'Connected account:',
    'تسجيل الخروج': 'Sign Out',
    'تم ربط حساب جوجل': 'Google account connected',
    'تم تسجيل الخروج. نسختك تبقى في Drive': 'Signed out. Your backup remains in Drive.',
    'تم رفع النسخة الاحتياطية إلى Drive': 'Backup uploaded to Google Drive',
    'تم حفظ النسخة الاحتياطية': 'Backup saved',
    'تم استيراد التفضيلات': 'Preferences imported',
    'لا توجد نسخة احتياطية في Drive لهذا الحساب': 'No Drive backup found for this account',
    'جارٍ فتح حساب جوجل…': 'Opening Google account…',
    'جارٍ النسخ إلى Drive…': 'Backing up to Drive…',
    'جارٍ البحث عن النسخة…': 'Searching for backup…',
    'جارٍ النسخ…': 'Backing up…',
    'جاري الاستيراد…': 'Importing…',
    'جاري الإضافة…': 'Adding…',
    'نسخ يومي تلقائي': 'Automatic Daily Backup',
    'إيقاف النسخ التلقائي': 'Turn Off Auto-Backup',
    'تم إيقاف النسخ التلقائي': 'Auto-backup turned off',
    'تم أخذ نسخة تلقائية': 'Auto-backup completed',
    'آخر نسخة تلقائية:': 'Last auto-backup:',
    'بانتظار أول نسخة…': 'Waiting for first backup…',
    'تضمين سجل الحافظة': 'Include Clipboard History',
    'تضمين كلمات المرور (الخزنة)': 'Include Passwords (Vault)',
    'كلمة سر النسخة (6 أحرف على الأقل)': 'Backup password (min. 6 characters)',
    'كلمة سر النسخة 6 أحرف على الأقل': 'Password must be at least 6 characters',
    'كلمة سر الخزنة في هذه النسخة': 'Vault password for this backup',
    'أدخل كلمة سر الخزنة لاستعادتها': 'Enter vault password to restore',
    'كلمة سر الخزنة خاطئة أو الملف تالف': 'Wrong vault password or corrupted file',
    'تعذّر تصدير الخزنة': 'Failed to export vault',
    'تعذّرت استعادة الخزنة': 'Failed to restore vault',
    'الملف لا يحتوي إعدادات صالحة': 'File does not contain valid settings',
    'ملف غير صالح: ليس نسخة من كيبورد تولقار برو': 'Invalid file: not a TOLQAR Keyboard Pro backup',
    'لا يوجد اتصال بالإنترنت': 'No internet connection',
    'تعذّر الاتصال بخدمة Google، حاول مرة أخرى': 'Could not connect to Google. Please try again.',
    'انتهت صلاحية الإذن، سجّل الدخول من جديد': 'Authorization expired — please sign in again.',
    'لم يتم اختيار ملف': 'No file selected',
    'تم إلغاء العملية': 'Action cancelled',
    'إرجاع كل الإعدادات للافتراضي': 'Reset All Settings to Default',
    'تمت إعادة الإعدادات للافتراضي': 'All settings reset to default',
    'لا يمكن التراجع عن هذا الإجراء بعد التنفيذ.': 'This action cannot be undone.',
    'اضغط للتأكيد': 'Tap to confirm',
    'اضغط مرة أخرى للتأكيد': 'Tap again to confirm',
    'اضغط مرة ثانية للتأكيد': 'Tap again to confirm',
    'اضغط مرة أخرى للحذف': 'Tap again to delete',

    // Help & About
    'فحص سريع': 'Quick Diagnostics',
    'تشغيل الفحص': 'Run Diagnostics',
    'تم الفحص': 'Diagnostics complete',
    'تم نسخ التقرير': 'Report copied',
    'تم نسخ الرابط': 'Link copied',
    'حل المشكلات': 'Troubleshooting',
    'الإصدار': 'Version',
    'الجهاز': 'Device',
    'التواصل': 'Contact',
    'تواصل معنا': 'Contact Us',
    'مراسلة الدعم': 'Email Support',
    'الإبلاغ عن مشكلة': 'Report an Issue',
    'الموقع': 'Website',
    'المطوّر': 'Developer',
    'تراخيص المصادر المفتوحة': 'Open-Source Licenses',
    'الكيبورد مفعّل': 'Keyboard Enabled',
    'الكيبورد الأساسي': 'Default Keyboard',
    'التفعيل': 'Setup Status',
    'ساعد أصدقاءك على كتابة أذكى وأسرع': 'Help friends type smarter and faster',
    'لا ترسل كلمات مرور أو بيانات حساسة': 'Never send passwords or sensitive data',

    // Keyboard Panels, Tools & Toasts
    'لوحات وأدوات الكتابة': 'Panels & Typing Tools',
    'تخصيص وإعدادات': 'Customization & Settings',
    'تبديل سريع': 'Quick Toggles',
    'حاسبة': 'Calculator',
    'المؤشر': 'Cursor Pad',
    'الرموز': 'Symbols',
    'زخارف': 'Decorations',
    'أدوات النص': 'Text Tools',
    'التاريخ والوقت': 'Date & Time',
    'اللغات': 'Languages',
    'الثيمات والمظهر': 'Themes & Look',
    'تغيير المظهر': 'Switch Theme',
    'قائمة لوحات المفاتيح': 'Switch Keyboard',
    'تبديل الكيبورد': 'Switch Keyboard',
    'إغلاق الكيبورد': 'Hide Keyboard',
    'إخفاء اللوحة': 'Hide Panel',
    'رجوع للكيبورد': 'Back to Keyboard',
    'لوحة الكتابة': 'Keyboard',
    'تحديد الكل': 'Select All',
    'إضافة وإدارة': 'Add & Manage',
    'اسحب بإصبعك لتحريك المؤشر': 'Drag your finger to move the cursor',
    'اضغط مطولاً ثم اسحب لتحديد النص': 'Long-press and drag to select text',
    'اضغط لإدراج التاريخ أو الوقت الحالي': 'Tap to insert current date or time',
    'التاريخ': 'Date',
    'الوقت': 'Time',
    'الوقت 24 ساعة': '24-Hour Time',
    'الهجري': 'Hijri Date',
    'الهجري بالأرقام': 'Hijri (Numeric)',
    'التاريخ بالأرقام العربية': 'Date (Arabic Digits)',
    'التاريخ كاملاً': 'Full Date',
    'تنسيق ISO': 'ISO Format',
    'الطابع الزمني': 'Timestamp',
    'إدراج المعادلة كاملة': 'Insert Full Equation',
    'عملية غير صحيحة': 'Invalid expression',
    'لا توجد نتيجة': 'No result',
    'خطأ': 'Error',
    'الزخرفة: يُستبدل النص المحدد أو آخر سطر': 'Replaces selected text or the last line',
    'يُطبَّق على النص المحدد أو آخر سطر': 'Applies to selected text or the last line',
    'اكتب نصاً أو حدّده أولاً ثم اختر النمط': 'Type or select text first, then pick a style',
    'اكتب نصاً أو حدّده ثم اختر النمط': 'Type or select text, then pick a style',
    'اكتب نصاً أو حدّده ثم اختر الأداة': 'Type or select text, then pick a tool',
    'هذا النمط لا ينطبق على هذا النص': 'This style doesn\'t apply to this text',
    'الزخرفة غير متاحة في حقول كلمة السر': 'Text styling is disabled in password fields',
    'غير متاح في حقول كلمة السر': 'Unavailable in password fields',
    'تم استبدال النص': 'Text replaced',
    'تم استرجاع الأصل': 'Original restored',
    'استرجاع الأصل': 'Restore Original',
    'تم استرجاع المحذوف': 'Deleted text restored',
    'تراجع عن الحذف': 'Undo Delete',
    'تم التراجع': 'Undone',
    'تمت الإعادة': 'Redone',
    'لا يوجد ما يُتراجع عنه': 'Nothing to undo',
    'لا يوجد ما يُعاد': 'Nothing to redo',
    'تغيّر النص، أعد المحاولة': 'Text changed — please try again',
    'النص فارغ': 'Text is empty',
    'تنظيف المسافات': 'Clean Spaces',
    'حذف الأسطر الفارغة': 'Remove Blank Lines',
    'حذف الأسطر المكررة': 'Remove Duplicate Lines',
    'ترتيب الأسطر أبجدياً': 'Sort Lines A–Z',
    'ترقيم الأسطر': 'Number Lines',
    'نقاط للأسطر': 'Bullet Lines',
    'سطر واحد': 'Join into One Line',
    'عكس النص': 'Reverse Text',
    'حروف كبيرة': 'UPPERCASE',
    'حروف صغيرة': 'lowercase',
    'أول حرف كبير': 'Title Case',
    'إزالة التشكيل': 'Remove Diacritics',
    'إزالة التطويل': 'Remove Elongation',
    'توحيد الهمزات': 'Normalize Alef/Hamza',
    'إحاطة بـ « »': 'Wrap in « »',
    'إصلاح لغة الكتابة': 'Fix Keyboard Layout',
    'فواصل عربي ⇄ إنجليزي': 'Swap Punctuation',
    'استخراج الروابط': 'Extract Links',
    'مطوّل': 'Elongated',
    'متباعد': 'Spaced',
    'مشطوب': 'Strikethrough',
    'تحته خط': 'Underline',
    '━ سطر ━': '━ Line ━',
    '✦ نجوم ✦': '✦ Stars ✦',
    '❖ معيّن ❖': '❖ Diamond ❖',
    '『 إطار 』': '『 Frame 』',
    '꧁ تاج ꧂': '꧁ Crown ꧂',
    '﴿ قرآني ﴾': '﴿ Ornate ﴾',
    'الرموز التي تستخدمها ستظهر هنا': 'Recently used symbols will appear here',
    'لم أتعرّف على الكلمة، جرّب مرة أخرى': 'Word not recognized — try again',
    'هذي الخانة تقبل الأرقام الإنجليزية فقط': 'This field accepts Western digits only',
    'المشاركة غير متاحة': 'Sharing unavailable',
    'افتح تطبيق كيبورد تولقار برو ثم الإعدادات': 'Open TOLQAR Keyboard Pro app to adjust settings',
    'وضع التجربة في المتصفح — على الجوال تكتب «كيبورد تولقار برو» في أي تطبيق': 'Browser preview mode — on Android, TOLQAR Keyboard Pro types in any app',
    'للأعلى ↑': 'Up ↑',
    'للأسفل ↓': 'Down ↓',
    'تحريك لليمين': 'Move Right',
    'تحريك لليسار': 'Move Left',
    'تقديم': 'Forward',
    'تأخير': 'Backward',
    'هي الأولى': 'Already first',
    'هي الأخيرة': 'Already last',
    'حرف': 'chars',
    'أسطر': 'lines',
    'ساعة': 'hr',
    'ساعات': 'hrs',
    'دقيقة': 'min',
    'دقائق': 'mins',
    'يوم': 'day',
    'أيام': 'days',
    'أشهر': 'months',
    'سنوات': 'years',
    '(تجريبي)': '(Demo)',

    // WhatsNew & FAQ titles
    'التراجع الذكي والحساب الفوري والأصوات': 'Smart Undo, Inline Math & 7 Sounds',
    'مركز الأدوات والزخرفة': 'Tool Hub & Text Decorations',
    'قسم «الإيماءات»': 'Unified Gestures Section',
    'صفحة المظهر أُعيد ترتيبها': 'Redesigned Appearance Editor',
    '«المميزات» أعيد تنظيمها': 'Reorganized Features Tab',
    'كلمات المرور المطوّرة': 'Upgraded Password Vault',
    'الخزنة والنسخ الاحتياطي': 'Encrypted Vault & Backups',
    'الإصدار 1.0': 'Version 1.0',
    'الكتابة': 'Typing',
    'الحافظة والعبارات': 'Clipboard & Phrases',
    'التخصيص': 'Customization',
    'الخصوصية': 'Privacy',
    'الإعدادات لا تُطبَّق': 'Settings aren\'t applying',
    'الكتابة الصوتية لا تعمل': 'Voice typing isn\'t working',
    'الترجمة لا تعمل': 'Translation isn\'t working',
    'الزر العائم «ترجمه» لا يظهر فوق التطبيقات': 'Floating Translate button doesn\'t appear',
    'لا يظهر زر «ترجمه» عند النسخ': 'Translate chip doesn\'t appear on copy',
    'لا تظهر اقتراحات': 'Suggestions aren\'t showing',
    'الكتابة بالسحب لا تتعرف على الكلمة': 'Glide typing misses a word',
    'الكيبورد لا يظهر': 'Keyboard doesn\'t appear',

    // Long Help / FAQ & Info paragraphs
    'تُحمَّل الإعدادات كلما فتحت الكيبورد. أغلقه وافتحه من جديد، وتأكد أن «كيبورد تولقار برو» هي اللوحة المختارة من الصفحة الرئيسية.': 'Settings reload each time the keyboard opens. Close and reopen it, and make sure TOLQAR Keyboard Pro is set as your default keyboard on the Home tab.',
    'تحتاج خدمة التعرف على الكلام في جهازك (Google). اضغط «تشغيل الفحص» أعلاه للتأكد من توفرها، وتحقق من الإنترنت ولغة الإملاء. لا تعمل في حقول كلمات المرور.': 'Requires your device\'s Speech Recognition service (Google). Tap "Run Diagnostics" above to verify availability and check your internet connection. Disabled in password fields.',
    'تحتاج إنترنت. انسخ النص أو حدّده ثم اضغط «ترجمه». لا تعمل في حقول كلمات المرور.': 'Requires an internet connection. Copy or select text, then tap Translate. Disabled in password fields.',
    'الاقتراحات معطّلة في حقول كلمات المرور ووضع الخصوصية. تأكد أن «اقتراحات الكلمات» مفعّلة من «الكتابة والاقتراحات».': 'Suggestions are disabled in password fields and Incognito Mode. Make sure "Word Suggestions" is enabled under Typing & Suggestions.',
    'أضف الكلمة إلى «قاموسي الشخصي» ثم اسحب مجدداً مروراً بحروفها. تعمل على الحروف العادية فقط وفي حقول النص العادية.': 'Add the word to "Personal Dictionary", then glide across its letters again. Works in standard text fields.',
    'من الصفحة الرئيسية فعّل «كيبورد تولقار برو» في إعدادات النظام، ثم اختَرها كلوحة أساسية.': 'From the Home tab, enable TOLQAR Keyboard Pro in System Settings, then select it as your default keyboard.',
    'كيبورد تولقار برو لا يرسل ولا يسجّل ما تكتبه. الاقتراحات والتعلّم وسجل الحافظة تبقى على جهازك. الميزتان اللتان تعتمدان على خدمة خارجية: الترجمة (عند طلبك فقط) والإملاء الصوتي (تعالجه خدمة الكلام في نظامك).': 'TOLQAR Keyboard Pro never logs or transmits what you type. Suggestions, learning, and clipboard history stay on your device. Only two optional features use external services: Translation (only when you tap it) and Voice Typing (handled by your OS speech service).',
    'لا شيء. لا حسابات ولا تحليلات ولا إعلانات ولا تتبّع، ولا يرسل كيبورد تولقار برو نصوصك إلى خوادمنا. ربط Google Drive اختياري، ويحفظ نسخة إعداداتك في حسابك أنت من جهازك مباشرة إلى Google.': 'Nothing. No accounts, no analytics, no ads, and no tracking. Optional Google Drive sync sends backups directly from your device to your own Drive.',
    'إعداداتك، اختصاراتك، قاموسك الشخصي، عباراتك، الكلمات المتعلَّمة، وسجل الحافظة المؤقت. كلها محلية، وتستطيع مسحها من هذه الصفحة أو بحذف التطبيق.': 'Your settings, shortcuts, personal dictionary, phrases, learned words, and clipboard history are all stored locally and can be cleared anytime.',
    'الإنترنت (للترجمة فقط) والاهتزاز (لاستجابة المفاتيح). ويمكنك اختيارياً منح إذن «الظهور فوق التطبيقات» لزر الترجمة العائم فقط. لا يطلب التطبيق إذن الميكروفون ولا الموقع ولا جهات الاتصال.': 'Internet (for translation only) and Vibration (for key haptics). Optionally "Display over other apps" for the floating translate button. Never requests Microphone, Location, or Contacts.',
    'يرجع كل الإعدادات والمظهر كما كانت أول مرة. تبقى ثيماتك المخصصة واختصاراتك وقاموسك الشخصي وعباراتك.': 'Resets all settings and appearance to factory defaults. Your custom themes, shortcuts, dictionary, and phrases are preserved.',
    'اربط حساب Google لحفظ نسخة إعداداتك في Drive واسترجاعها على أي هاتف. الربط اختياري: يتصل الجهاز بـ Google مباشرة ولا يمر شيء بخوادمنا، وتُحفظ النسخة في مجلد خاص بالتطبيق لا يراه غيره. وتبقى خيارات الحفظ في ملف أدناه.': 'Link your Google account to back up and restore settings across devices via Drive. Optional and direct — nothing passes through our servers.',
    'النسخة تُحفظ فقط في المكان الذي تختاره: ملف على جهازك، أو حساب Google Drive إن ربطته. لا تمر بخوادمنا.': 'Backups are stored only where you choose: a local file or your own Google Drive.',
    'لا تتضمّن النسخة الكلمات المتعلَّمة. سجل الحافظة والخزنة اختياريان أدناه.': 'Learned words are excluded. Clipboard history and Vault are optional below.',
    'يحتوي ما نسخته من نصوص، فاحفظ الملف في مكان آمن': 'Contains your copied snippets — keep the backup file safe.',
    'تُشفَّر بكلمة سر تختارها أنت، ولا تُستعاد بدونها. تحتاج بصمتك أو رمز القفل': 'Encrypted with your chosen password. Requires biometrics or device PIN.',
    'احفظ هذه الكلمة في مكان آمن: إن نسيتها لا يمكن استعادة كلمات المرور من هذه النسخة.': 'Save this password safely — forgotten passwords cannot be recovered.',
    'سجل الحافظة يبقى على جهازك فقط. النصوص المعلَّمة حساسة وحقول كلمات المرور ووضع الخصوصية لا تُسجَّل أبداً.': 'Clipboard history stays on your device. Sensitive text, password fields, and Incognito Mode are never recorded.',
    'صمّم ثيمك بألوانك وشكل أزرارك، ويُحفظ هنا ويُطبَّق على لوحة المفاتيح.': 'Design your own theme with custom colors and key styles.',
    'من صورة أو لقطة فيديو أو كلمات. و«استيراد» يضيف صورك الجاهزة (PNG شفاف) كما هي، دفعة واحدة. تبقى على جهازك وتُرسل من الكيبورد بلمسة.': 'Create from photos, video frames, or text, or batch-import transparent PNGs. Everything stays on-device.',
    'اكتب الاختصار ثم اضغط الاقتراح (أو المسافة إن كان التوسيع عند المسافة مفعّلاً) ليتحوّل إلى المحتوى كاملاً: نص طويل، أسطر متعددة، رابط، رقم حساب، أو أي شيء تلصقه كثيراً.': 'Type a shortcut and tap the suggestion (or press Space) to expand it into full text, links, or snippets.',
    'دعم اللغتين العربية والإنجليزية بالكامل': 'Full Arabic & English Bilingual Support',
    'أصبحت واجهة التطبيق ولوحة المفاتيح والترجمة العائمة والملء التلقائي تدعم اللغتين العربية (RTL) والإنجليزية (LTR) بالكامل مع تبديل فوري من الأعلى أو من إعدادات اللغة.': 'The app, keyboard panels, floating translator, and autofill now fully support Arabic (RTL) and English (LTR) with instant switching from the header or Language settings.',
    'جرّب «كيبورد تولقار برو»، لوحة مفاتيح عربية وإنجليزية ذكية: كتابة بالسحب، إملاء صوتي، ترجمة فورية، حافظة واختصارات، وخصوصية كاملة.': 'Try TOLQAR Keyboard Pro — a smart Arabic & English keyboard with glide typing, voice input, instant translate, clipboard, vault, and complete privacy.',

    // Additional UI labels, sub-tabs, tooltips, and descriptions verified in full audit
    'المظهر': 'Appearance',
    'اللغة': 'Language',
    'اللمس': 'Touch',
    'المسافة': 'Spacebar',
    'المفاتيح': 'Keys',
    'الميكروفون': 'Microphone',
    'النص': 'Text',
    'الأرقام': 'Numbers',
    'الحروف والأرقام': 'Letters & Numbers',
    'الأرقام والحروف': 'Numbers & Letters',
    'الخيارات': 'Options',
    'السجل': 'History',
    'السفلي': 'Bottom Row',
    'الأول': 'First',
    'الثاني': 'Second',
    'الترتيب': 'Order',
    'الإخفاء الذكي': 'Smart Auto-Hide',
    'التكبير والمسافات': 'Zoom & Spacing',
    'إضافة إلى المفضلة': 'Add to Favorites',
    'شريط الأدوات': 'Toolbar',
    'تحديد': 'Select',
    'تسمية': 'Label',
    'تشكيل': 'Diacritics',
    'التشكيل': 'Diacritics',
    'تصغير': 'Shrink',
    'تصميم جديد': 'New Design',
    'جرّب هنا': 'Try here',
    'حافظة': 'Clipboard',
    'رقمي': 'Digital',
    'رموز': 'Symbols',
    'عادي': 'Regular',
    'عرض': 'Width',
    'عريض': 'Bold',
    'عند الضغط': 'On Press',
    'قوالب جاهزة': 'Presets',
    'للتحرير': 'For Editing',
    'مؤشر': 'Cursor',
    'مختصر': 'Compact',
    'نص الفقاعة': 'Popup Text',
    'هجري': 'Hijri',
    'هذا الزر': 'This Key',
    'هذا الصف': 'This Row',
    'تواصل': 'Contact',
    'تم حفظ الاسم': 'Name saved',
    'تم حفظ التعديل': 'Changes saved',
    'لم يتم الحفظ': 'Not saved',
    'وصلت للحد الأقصى': 'Maximum limit reached',
    'كلمة متعلَّمة': 'learned words',
    'اكتب رسالة…': 'Type a message…',
    'الإملاء الصوتي:': 'Voice Typing:',
    'الترجمة:': 'Translation:',
    'الثيم:': 'Theme:',
    'عرض الزر:': 'Key Width:',
    'عنصر': 'item',
    'كل الإعدادات والتفضيلات': 'All settings & preferences',
    'تم العثور على نسخة. راجع التفاصيل أدناه': 'Backup found. Review details below.',
    'تعذّر الحفظ في هذا المكان، جرّب مكاناً آخر': 'Could not save here — try another location.',
    'تعذّرت آخر محاولة. اضغط «نسخ الآن» أو أعد الاختيار من مكان آخر.': 'Last attempt failed. Tap Back Up Now or pick another location.',
    'يرجى اختيار السماح باستخدام Google Drive عند ظهور نافذة الإذن.': 'Please allow Google Drive access when prompted.',
    'إعداد الربط غير مكتمل: أضف بصمة SHA-1 لمفتاح التوقيع في Google Cloud (راجع DRIVE_SETUP.md)': 'Drive setup incomplete: add your signing SHA-1 fingerprint in Google Cloud (see DRIVE_SETUP.md).',
    'فعّل Google Drive API في مشروع Google Cloud (راجع DRIVE_SETUP.md)': 'Enable Google Drive API in your Google Cloud project (see DRIVE_SETUP.md).',
    'المظهر، الأحجام، الصوت، الترجمة، الكتابة بالسحب، الإملاء…': 'Themes, sizing, sounds, translation, glide typing, voice…',
    'الضغط المطوّل، السحب على المسافة، والقائمة المنبثقة': 'Long-press, spacebar cursor, and popup menu',
    'اضغط على الرسالة لتحديد النص. (في التطبيق الحقيقي: اضغط مطولاً على الكلام)': 'Tap the message to select text. (In real apps, long-press any text.)',
    'اضغط على رقم البطاقة أو الاسم أو التاريخ لنسخه': 'Tap the card number, name, or expiry date to copy',
    'الكتابة: ابدأ بالحرف الأول وانتهِ عند الأخير مروراً بحروف الكلمة. وإن لم تُعرف الكلمة أضفها إلى «قاموسي الشخصي».': 'Glide: start on the first letter and slide through each letter. Add unknown words to Personal Dictionary.',
    'المؤشر: ابدأ السحب من منتصف المسافة، وزِد السرعة إن احتجت حركة أقل لقطع المسافة نفسها.': 'Cursor: slide from the middle of Spacebar. Increase speed for wider movement.',
    'الحذف: كل مسافة تسحبها تحذف كلمة، فارفع إصبعك عند الكلمة التي تريد التوقف عندها.': 'Delete: slide left/right from Backspace to delete word by word; lift when done.',
    'يتبع الثيم حتى تحرّكه': 'Follows theme until customized',
    'يظهر الشريط عند وجود اقتراح يناسب كتابتك فقط، وإلا يعود شريط الأدوات': 'Shows suggestions only when matches exist; otherwise displays the toolbar',
    'يُضبط مع شدة الاهتزاز وأنماط الصوت': 'Configured with vibration intensity and sound styles',
    'يُنفَّذ المسح عند فتح الكيبورد في المرة التالية. اضغط الزر مرتين للتأكيد.': 'Clears next time the keyboard opens. Tap twice to confirm.',
    'يوجد رمز قديم محفوظ في هذه البطاقة وسيُحذف عند الحفظ.': 'An old security code is stored on this card and will be removed on save.',
    'عدّل ما تريده فقط، وما لا تغيّره يبقى من ترتيبك ويتبعه إذا عدّلته لاحقاً': 'Edit only what you need; untouched keys stay synced with your base layout.',
    'تواصل — كيبورد تولقار برو': 'Contact — TOLQAR Keyboard Pro',
    'استفسار — كيبورد تولقار برو': 'Inquiry — TOLQAR Keyboard Pro',
    'بلاغ مشكلة — كيبورد تولقار برو': 'Bug Report — TOLQAR Keyboard Pro',
    'صوت كيبورد تولقار برو': 'TOLQAR Keyboard Pro Sound',
    'اختصار وكلمة': 'Shortcut & Word',
    '✓ السلام عليكم': '✓ Hello there',
    'مرحباً': 'Hello',
    'أهلاً': 'Welcome',
    'ملاحظة سرية': 'Secret Note',
    'بريد العمل': 'Work Email',
    'عنوان المنزل': 'Home Address',
    'عنوان العمل': 'Work Address',
    'العنوان الوطني': 'National Address',
    'الهوية الوطنية': 'National ID',
    'جواز السفر': 'Passport',
    'رخصة القيادة': 'Driver\'s License',
    'هوية الإقامة': 'Residency ID',
    'الفيزا': 'Visa',
    'الماستر': 'Mastercard',
    'بطاقة الماستر': 'Mastercard',
    'أمريكان إكسبريس': 'American Express',
    'مدى': 'Mada',
    'رمز شبكة الواي فاي': 'Wi-Fi Password',
    'رمز الدخول للمبنى': 'Building Access Code',
    'حساب التوفير': 'Savings Account',
    'آيبان الراتب': 'Salary IBAN',
    'حساب جوجل': 'Google Account',
    'حساب تويتر': 'X / Twitter Account',
    'حساب الإنستغرام': 'Instagram Account',
    'نتفلكس': 'Netflix',
    'متجر أمازون': 'Amazon Store',
    'الخزنة فارغة، اضغط': 'Vault is empty — tap',
    'لإضافة كلمات مرور من التطبيق': 'to add passwords from the app',
    'لا توجد اختصارات بعد، اضغط': 'No shortcuts yet — tap',
    'لإضافة اختصار': 'to add a shortcut',
    'لحفظ النص المحدد أو المنسوخ': 'to save selected or copied text',
    'اضغط': 'Tap',
    'مشاركة رابط': 'Share link',
    'إدراج المعادلة كاملة': 'Insert Full Equation',
    'الضغط المطوّل على إنتر في العربية يضيف «ـ» لتطويل الكلمة، مثل «اســـلام»': 'Long-press Enter in Arabic to add tatweel elongation (ـ)',
    'الضغطة العادية تكتب «ڪ»، والضغط المطوّل يفتح النافذة وعليها «ك» محدّدة (ثم «گ»)': 'Tap inserts «ڪ»; long-press offers «ك» and «گ»',
    'تعالجه خدمة التعرف على الكلام في نظامك، وليس كيبورد تولقار برو.': 'Processed by your device\'s speech service, not TOLQAR Keyboard Pro.',
    'خط الواجهة، من IBM، بترخيص SIL Open Font License 1.1 (OFL). يُسمح باستخدامه وتضمينه وتوزيعه بحرية مع الإبقاء على إشعار الترخيص.': 'Interface typeface by IBM under the SIL Open Font License 1.1 (OFL). Free to use, embed, and distribute with license notice.',
    'عند ضغطك «ترجمه» يُرسَل النص الذي تترجمه فقط إلى خدمة ترجمة عبر الإنترنت (واجهة Google Translate العامة، وMyMemory كبديل)، وتسري عليها سياسة خصوصية مزوّدها.': 'When you tap Translate, only the text you translate is sent to an online translation service (Google Translate public endpoint with MyMemory fallback).',
    'اختر ملف نسخة احتياطية محفوظ على هذا الجهاز أو في مكان آخر. ستُستبدل الإعدادات الحالية. (للاسترجاع من Drive استعمل زر «إسترجاع» في قسم المزامنة أعلاه.)': 'Choose a backup file from this device or cloud storage. Current settings will be replaced. (Use Restore above for Google Drive backups.)',
    'انسخ إعداداتك وقاموسك المستخدم والمفضلة إلى Google Drive. عند استبدال هاتف جديد أو حذف الكيبورد وتثبيته من جديد، يمكنك استرجاع النسخة الاحتياطية إلى ذاكرة الهاتف.': 'Back up your settings, dictionary, and favorites to Google Drive to easily restore them on a new phone or fresh install.',
    'تُحدَّث نسخة واحدة في الملف الذي تختاره مرة كل يوم تقريباً، وتتم أثناء استخدامك للكيبورد. اختر Google Drive من نافذة الحفظ لتصل النسخة إلى حسابك، أو أي مجلد على جهازك. النسخة اليومية لا تتضمّن الخزنة؛ خذ نسخة الخزنة يدوياً من القسم التالي.': 'Updates one backup file daily while you type. Pick Google Drive or any local folder. Daily backups exclude the Vault; export the Vault manually below.',
    'بعد النسخ يظهر الزر فوق التطبيق. إن لم يظهر فتأكد من تفعيل الزر العائم ومنح إذن «الظهور فوق التطبيقات»، ومن أن كيبورد تولقار برو هو لوحة المفاتيح الحالية.': 'After copying, the floating button appears over the app. Make sure the floating button is enabled, overlay permission is granted, and TOLQAR is active.',
    'تطابق الكتابة بالسحب مساركَ مع كلمات قاموس اللوحة وكلماتك المتعلَّمة وقاموسك الشخصي، فتتحسّن كلما كتبت أكثر. بعد السحب تظهر بدائل في شريط الاقتراحات لتصحيح الكلمة بلمسة. تعمل في حقول النص العادية على الحروف العربية والإنجليزية.': 'Glide typing matches your swipe path against the built-in, learned, and personal dictionaries, showing alternatives in the suggestion bar. Works in Arabic and English.',
    'عدد الاقتراحات غير ثابت: تظهر كل الاقتراحات المتاحة، الأنسب أقصى اليمين، ويُمرَّر الشريط للمزيد. وتراعي الكلمة التي سبقت ما تكتبه. تتم كل الاقتراحات على جهازك دون إنترنت. في حقول كلمات المرور تتوقف الاقتراحات والتعلّم تلقائياً.': 'Dynamic suggestions scroll horizontally with the best match first, using context from the previous word — 100% offline. Automatically disabled in password fields.',
    'لا يختفي شريط الاقتراحات أثناء الكتابة. يظهر صف الأدوات عند الحقل الفارغ أو بعد إنتر أو مسافتين أو في حقول كلمة السر والأرقام، وتعود الاقتراحات بمجرد الكتابة. زر صغير في آخر الشريط يفتح الأدوات متى شئت (مع وضع الشريط «يتبدّل مع الاقتراحات»)': 'Suggestions stay visible while typing; the toolbar appears in empty fields or password/number fields, with a quick button to switch anytime.',
    'يُحفظ على جهازك فقط (حتى 200 عنصر غير مثبّت، والحد قابل للتغيير من صفحة «الحافظة»)، وتستطيع مسحه في أي وقت من هنا.': 'Stored locally only (up to 200 unpinned items, configurable in Clipboard settings) and can be cleared anytime.',
    'يقترح لك الكيبورد حساب التطبيق المفتوح تلقائياً، وتجد المحفظة أيضاً من زر القفل في تبويب الحافظة (أو زر «خزنة» من «ترتيب الأشرطة»). ما تنسخه من هنا لا يدخل سجل الحافظة وتُمسح بعد 30 ثانية. لنسخها احتياطياً استخدم «النسخ الاحتياطي».': 'Automatically suggests matching accounts for the open app. Also accessible from the lock icon in Clipboard. Copied secrets bypass history and auto-clear in 30s.',
    'وتكلّم، وسيُدرج النص في الحقل. يعالج صوتَك خدمةُ التعرف على الكلام في نظامك (غالباً Google) وقد تتطلب إنترنت، ولا يمر عبر خوادم كيبورد تولقار برو. غير متاح في حقول كلمات المرور.': 'and speak — text inserts automatically. Processed by your system speech service, never TOLQAR servers. Disabled in password fields.',

    // What's New release descriptions
    'جديد: 7 أنماط أصوات واقعية ومرتّبة (كلاسيك، حديث، ناعم، واضح، عميق، ميكانيكي، هادئ) بنقرات فيزيائية طبيعية وتحميل فوري بدون ثقل. وتراجع فوري عن الحذف بالسحب من شريط الاقتراحات مع زري «تراجع» و«إعادة»، وحساب فوري عند كتابة «=»، وسجل الحاسبة، وفلترة ذكية للحافظة، و6 أدوات نص جديدة، و3 ثيمات حصرية.': '7 realistic key sound profiles with instant lazy loading, swipe-delete undo with Undo/Redo, inline math on "=", calculator history, smart clipboard filters, 6 new text tools, and 3 exclusive themes.',
    'زر الإعدادات في الكيبورد صار «مركز أدوات»: شبكة اختصارات سريعة (الحافظة، العبارات، الملصقات، الترجمة، الحاسبة، كلمات المرور…) ومفاتيح تبديل للصوت والاهتزاز وصف الأرقام. وجديد: «الزخرفة» تحوّل النص المحدد أو آخر سطر إلى أنماط عربية (مطوّل، نجوم، قرآني، تاج…) وإنجليزية (Bold، Script، Fraktur…).': 'The keyboard settings key is now Tool Hub — a quick grid for Clipboard, Phrases, Stickers, Translate, Calculator, Passwords, and instant toggles, plus Text Decorations for Arabic & English.',
    'جديد: اصنع ملصقاتك الخاصة من صورة أو لقطة فيديو أو كلمات، بأشكال وإطارات وخطوط عربية، واحفظها في «ملصقاتي». وفي الكيبورد لوحة ملصقات جديدة (الأخيرة، المفضلة، الكل…) تُرسل الملصق صورةً مباشرة إلى المحادثة، مع ملصقات بداية عربية جاهزة.': 'Create custom stickers from photos, video frames, or text with shapes, borders, and fonts, then send them directly from the keyboard\'s Stickers panel.',
    'صار الكتابة بالسحب وتحريك المؤشر والحذف بالسحب في صفحة واحدة مرتّبة، ومعها قسم «السحب واللمس والاهتزاز» في المميزات. جديد: حذف كلمة كاملة بسحب مفتاح الحذف، وضبط سرعة المؤشر.': 'Glide typing, spacebar cursor, and swipe-to-delete are now unified in one Gestures page, with adjustable cursor speed and whole-word swipe delete.',
    'تخصيص الكيبورد صار بأقسام واضحة: الواجهة، الخلفية والزجاج، شكل الأزرار، الإحساس عند الضغط، الحروف، الكيبورد، الشريط، مع معاينة حيّة. وأُضيف انحناء الزوايا، شفافية الأزرار، الإطار، الأبعاد الثلاثة، التوهّج، ارتفاع أفقي مستقل، مسافة من الأسفل، وحجم الشريط.': 'Redesigned appearance editor with live preview and controls for corner radius, key opacity, borders, 3D depth, glow, landscape height, bottom margin, and toolbar size.',
    'كل ما يعمل داخل الكيبورد صار في «المميزات» بتسلسل واضح: المظهر، محرّك الكتابة، الإنتاجية والاختصارات، البيانات داخل الكيبورد، ثم الصوت واللمس، مع حالة التفعيل لكل ميزة. وبقي «المزيد» للتطبيق والخصوصية والنسخ الاحتياطي والدعم، والبحث فيه يصل لكل الميزات.': 'All keyboard capabilities are organized under Features with live status badges, while More holds app settings, privacy, backup, and support with unified search.',
    'دخول بحساب Google ونسخة احتياطية واسترجاع من مجلد خاص بالتطبيق، دون أي خادم وسيط.': 'Sign in with Google to back up and restore from your private app folder with no middleman server.',
    'ملء تلقائي لكلمات المرور في المواقع والتطبيقات بتأكيد البصمة مع عرض حفظ الحساب الجديد، اقتراح ذكي في الكيبورد لحساب التطبيق المفتوح، رموز تحقق بخطوتين (2FA)، فحص أمان للضعيف والمكرر والقديم، مفضلة، مولّد كلمات سر بخيارات، وفتح الموقع.': 'Biometric autofill across apps & websites, smart keyboard account suggestions, 2FA TOTP codes, security checkup, password generator, and favorites.',
    'خزنة كلمات مرور مشفّرة تُفتح ببصمتك وتُكتب مباشرة في أي حقل من الكيبورد، وصفحة إعدادات للحافظة (ترتيب، حد أقصى، حذف تلقائي)، ونسخ احتياطي يشمل الخزنة بكلمة سر خاصة.': 'Encrypted biometric password vault, configurable clipboard settings, and password-protected vault backups.',
    'أول إصدار عام: كيبورد عربي وإنجليزي سريع يحترم خصوصيتك، بلا إعلانات ولا حسابات ولا تتبّع.': 'Initial public release: fast, privacy-first Arabic & English keyboard with zero ads, accounts, or tracking.',
    'اقتراحات ذكية وتصحيح، قاموس شخصي واختصارات، كتابة بالسحب، إملاء صوتي، وحاسبة وأرقام مدمجة.': 'Smart predictions, autocorrect, personal dictionary, shortcuts, glide typing, voice input, and built-in calculator.',
    'سجل حافظة محلي بتبويبات مع تثبيت، وعبارات سريعة جاهزة قابلة للتعديل، مع مكتبة أذكار وآيات وردود للأعمال.': 'On-device tabbed clipboard with pinning, customizable quick phrases, and built-in template libraries.',
    'زر «ترجمه» عند النسخ مع كشف تلقائي للغة، ويعمل عند طلبك فقط ولا يُرسل أي شيء قبل ضغطك.': 'Copy-to-translate button with auto language detection — only runs when you tap it.',
    'ثيمات جاهزة ومحرر ثيمات كامل، ترتيب الشريطين بالسحب، أبعاد المفاتيح، وتسعة أنماط صوتية مع اهتزاز ذكي.': 'Preset themes, full theme editor, drag-to-reorder toolbars, key sizing, sound profiles, and smart haptics.',
    'وضع الخصوصية، حماية تلقائية لحقول كلمات المرور والنصوص الحساسة، ونسخ احتياطي محلي للتفضيلات.': 'Incognito mode, automatic protection for password fields and sensitive text, and local backups.'
  };

  // Dynamic regex patterns for interpolated Arabic strings
  const PATTERNS = [
    [/^نبدأ — الخطوة (\d+) من (\d+)$/, 'Get Started — Step $1 of $2'],
    [/^الخطوة (\d+) من (\d+)$/, 'Step $1 of $2'],
    [/^الثيم:\s*(.+?)\s*·\s*الأبعاد والخط$/, (_, th) => 'Theme: ' + translate(th) + ' · Size & Font'],
    [/^يتبع إعداد هاتفك — الآن:\s*(ليلي|نهاري)\.\s*ثيم لوحة المفاتيح مستقل، يُختار من «المميزات»\.$/, (_, m) => `Follows your phone setting (currently ${m === 'ليلي' ? 'Dark' : 'Light'}). Keyboard theme is independent under Features.`],
    [/^(واجهة داكنة دائماً\.|واجهة فاتحة دائماً\.)\s*ثيم لوحة المفاتيح مستقل، يُختار من «المميزات»\.$/, (_, m) => `${DICT[m] || m} Keyboard theme is independent under Features.`],
    [/^كل ما يعمل داخل لوحة المفاتيح في (\d+) ميزة،.*$/, 'All $1 keyboard features organized by workflow: Look, Typing, Productivity, Data, Stickers & Sound. Everything runs on-device.'],
    [/^اللغة المكتشفة:\s*(.+)$/, 'Detected: $1'],
    [/^وضع اليد الواحدة:\s*(يمين|يسار|متوقف)$/, (_, s) => 'One-Handed Mode: ' + (DICT[s] || s)],
    [/^تم تطبيق\s+(.+)$/, (_, n) => 'Applied ' + translate(n)],
    [/^تم تحميل تصميم «(.+)»$/, (_, n) => 'Loaded "' + translate(n) + '" design'],
    [/^تم النقل إلى «(.+)»$/, (_, n) => 'Moved to "' + translate(n) + '"'],
    [/^تم تكرار «(.+)» في الشريط (الأول|الثاني)$/, (_, n, r) => `Duplicated "${translate(n)}" to Row ${r === 'الأول' ? '1' : '2'}`],
    [/^هل أنت متأكد من حذف كل عناصر «(.+)»؟$/, (_, n) => `Delete all items in "${translate(n)}"?`],
    [/^هل أنت متأكد من «(.+)»؟$/, (_, n) => `Are you sure you want to "${translate(n)}"?`],
    [/^موجودة في «(.+)»$/, (_, n) => `Already in "${translate(n)}"`],
    [/^هذه العبارة موجودة في «(.+)»$/, (_, n) => `This phrase already exists in "${translate(n)}"`],
    [/^عبارات «(.+)»$/, (_, n) => `"${translate(n)}" Phrases`],
    [/^العناصر المثبّتة \((\d+)\)$/, 'Pinned ($1)'],
    [/^قبل (\d+) (دقيقة|دقائق|ساعة|ساعات|يوم|أيام|شهر|أشهر|سنة|سنوات)$/, (_, n, u) => {
      const m = { 'دقيقة':'m','دقائق':'m','ساعة':'h','ساعات':'h','يوم':'d','أيام':'d','شهر':'mo','أشهر':'mo','سنة':'y','سنوات':'y' };
      return `${n}${m[u] || ''} ago`;
    }],
    [/^قبل (دقيقتين|ساعتين|يومين|شهرين|سنتين)$/, (_, u) => {
      const m = { 'دقيقتين':'2m','ساعتين':'2h','يومين':'2d','شهرين':'2mo','سنتين':'2y' };
      return `${m[u]} ago`;
    }],
    [/^(\d+) (حساب|حسابات|عنصر|عناصر|ملصق|ملصقاً|ملصقات|كلمة|كلمات|عبارة|عبارات|اختصار|اختصارات|زر|أزرار|ثيم|ثيمات|ميزة)$/, (_, n, u) => {
      const map = {
        'حساب':'account','حسابات':'accounts','عنصر':'item','عناصر':'items',
        'ملصق':'sticker','ملصقاً':'stickers','ملصقات':'stickers',
        'كلمة':'word','كلمات':'words','عبارة':'phrase','عبارات':'phrases',
        'اختصار':'shortcut','اختصارات':'shortcuts','زر':'button','أزرار':'buttons',
        'ثيم':'theme','ثيمات':'themes','ميزة':'feature'
      };
      return `${n} ${map[u] || u}`;
    }],
    [/^(\d+) كلمة \/ (\d+) حرف$/, '$1 words / $2 chars'],
    [/^الإصدار\s+([\d.]+)$/, 'Version $1'],
    [/^آخر نسخة تلقائية:\s*(.+)$/, 'Last auto-backup: $1'],
    [/^عرض الزر:\s*(.+)$/, 'Key Width: $1'],
    [/^تمت الاستعادة، ومعها (\d+) عنصراً من الخزنة$/, 'Restored with $1 vault items'],
    [/^ينتهي\s+(.+)$/, 'Expires $1'],
    [/^وصلت للحد الأقصى:\s*(\d+)$/, 'Maximum limit reached: $1']
  ];

  // Classes / selectors that hold user data or Arabic keyboard typing keys (never translate)
  const SKIP_SELECTOR = '[data-no-i18n], .key .lb, .key .hint, .pop-b, #preview, .tr-src, .tr-out, .cl-txt, .ph-t, .vt-sub, .vt-val, .vt-code, code, pre';

  let currentPref = 'auto';
  let currentLang = 'ar';
  let observer = null;
  let rafPending = false;
  const dirtyRoots = new Set();

  function detectSystemLang() {
    try {
      if (window.Android && typeof window.Android.systemLang === 'function') {
        return window.Android.systemLang() === 'en' ? 'en' : 'ar';
      }
    } catch (e) {}
    try {
      const nav = (navigator.language || 'ar').toLowerCase();
      return nav.startsWith('ar') ? 'ar' : 'en';
    } catch (e) {
      return 'ar';
    }
  }

  function resolveLang(pref) {
    if (pref === 'en' || pref === 'ar') return pref;
    return detectSystemLang();
  }

  function readPrefFromSettings() {
    try {
      const raw = (window.Android && typeof window.Android.loadSettings === 'function')
        ? window.Android.loadSettings()
        : (localStorage.getItem('harf.app') || localStorage.getItem('harf.s') || '{}');
      const obj = JSON.parse(raw || '{}');
      if (obj && (obj.uiLang === 'ar' || obj.uiLang === 'en' || obj.uiLang === 'auto')) {
        return obj.uiLang;
      }
    } catch (e) {}
    return 'auto';
  }

  function translate(str) {
    if (!str || currentLang !== 'en') return str;
    if (!AR_RE.test(str)) return str;
    const trimmed = str.trim();
    if (!trimmed) return str;

    // 1. Exact dictionary match
    if (Object.prototype.hasOwnProperty.call(DICT, trimmed)) {
      const lead = str.match(/^\s*/)[0];
      const trail = str.match(/\s*$/)[0];
      return lead + DICT[trimmed] + trail;
    }

    // 2. Dynamic regex pattern match
    for (let i = 0; i < PATTERNS.length; i++) {
      const [re, rep] = PATTERNS[i];
      if (re.test(trimmed)) {
        const res = trimmed.replace(re, rep);
        const lead = str.match(/^\s*/)[0];
        const trail = str.match(/\s*$/)[0];
        return lead + res + trail;
      }
    }

    return str;
  }

  function shouldSkipEl(el) {
    if (!el || el.nodeType !== 1) return false;
    const tag = el.tagName;
    if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'TEXTAREA' || tag === 'INPUT') return true;
    try {
      if (el.matches && el.matches(SKIP_SELECTOR)) return true;
      if (el.closest && el.closest('[data-no-i18n]')) return true;
    } catch (e) {}
    return false;
  }

  function translateTextNode(node) {
    const parent = node.parentElement;
    if (!parent || shouldSkipEl(parent)) return;
    const val = node.nodeValue;
    if (!val || !val.trim()) return;

    if (!ORIG_TEXT.has(node)) {
      if (AR_RE.test(val)) {
        ORIG_TEXT.set(node, val);
      } else {
        return;
      }
    } else if (currentLang === 'en' && AR_RE.test(val) && val !== ORIG_TEXT.get(node)) {
      // Dynamic JS updated textContent with a fresh Arabic string
      ORIG_TEXT.set(node, val);
    }

    const orig = ORIG_TEXT.get(node);
    const target = currentLang === 'en' ? translate(orig) : orig;
    if (node.nodeValue !== target) {
      node.nodeValue = target;
    }
  }

  function translateAttrs(el) {
    if (!el || el.nodeType !== 1) return;
    const tag = el.tagName;
    if (tag === 'SCRIPT' || tag === 'STYLE') return;
    if (el.hasAttribute && el.hasAttribute('data-no-i18n')) return;

    let map = ORIG_ATTR.get(el);
    for (let i = 0; i < ATTRS.length; i++) {
      const a = ATTRS[i];
      if (!el.hasAttribute(a)) continue;
      const v = el.getAttribute(a);
      if (!v) continue;
      if (!map) {
        if (!AR_RE.test(v)) continue;
        map = {};
        ORIG_ATTR.set(el, map);
      }
      if (!(a in map)) {
        if (AR_RE.test(v)) map[a] = v;
        else continue;
      } else if (currentLang === 'en' && AR_RE.test(v) && v !== map[a]) {
        map[a] = v;
      }
      const orig = map[a];
      const target = currentLang === 'en' ? translate(orig) : orig;
      if (v !== target) el.setAttribute(a, target);
    }
  }

  function translateTree(root) {
    const target = root || document.body;
    if (!target) return;
    if (target.nodeType === 3) {
      translateTextNode(target);
      return;
    }
    if (target.nodeType === 1) {
      translateAttrs(target);
    }
    const walker = document.createTreeWalker(target, NodeFilter.SHOW_ELEMENT | NodeFilter.SHOW_TEXT, null);
    let n;
    while ((n = walker.nextNode())) {
      if (n.nodeType === 3) translateTextNode(n);
      else if (n.nodeType === 1) translateAttrs(n);
    }
  }

  function flushDirty() {
    rafPending = false;
    if (!dirtyRoots.size) return;
    const roots = Array.from(dirtyRoots);
    dirtyRoots.clear();
    for (let i = 0; i < roots.length; i++) {
      translateTree(roots[i]);
    }
  }

  function scheduleTranslate(node) {
    if (!node) return;
    dirtyRoots.add(node);
    if (!rafPending) {
      rafPending = true;
      if (typeof queueMicrotask === 'function') queueMicrotask(flushDirty);
      else Promise.resolve().then(flushDirty);
    }
  }

  function startObserver() {
    if (observer || typeof MutationObserver === 'undefined' || !document.body) return;
    observer = new MutationObserver(function (mutations) {
      if (currentLang !== 'en') return;
      for (let i = 0; i < mutations.length; i++) {
        const m = mutations[i];
        if (m.type === 'childList') {
          for (let j = 0; j < m.addedNodes.length; j++) {
            scheduleTranslate(m.addedNodes[j]);
          }
        } else if (m.type === 'characterData') {
          scheduleTranslate(m.target);
        } else if (m.type === 'attributes') {
          translateAttrs(m.target);
        }
      }
    });
    observer.observe(document.body, {
      childList: true,
      subtree: true,
      characterData: true,
      attributes: true,
      attributeFilter: ATTRS
    });
  }

  function applyLang(pref, opts) {
    const nextPref = (pref === 'ar' || pref === 'en' || pref === 'auto') ? pref : readPrefFromSettings();
    currentPref = nextPref;
    currentLang = resolveLang(nextPref);

    const html = document.documentElement;
    if (html) {
      html.lang = currentLang;
      html.dir = currentLang === 'en' ? 'ltr' : 'rtl';
      html.dataset.uiLang = currentLang;
    }
    if (document.title) {
      document.title = currentLang === 'en' ? 'TOLQAR Keyboard Pro' : 'كيبورد تولقار برو — TOLQAR Keyboard Pro';
    }
    if (document.body) {
      translateTree(document.body);
      startObserver();
    }
    if (!opts || !opts.silent) {
      try {
        window.dispatchEvent(new CustomEvent('tolqar:langchange', { detail: { lang: currentLang, pref: currentPref } }));
      } catch (e) {}
    }
    return currentLang;
  }

  // Initialize immediately so <html dir="..."> is set before first paint
  currentPref = readPrefFromSettings();
  currentLang = resolveLang(currentPref);
  if (document.documentElement) {
    document.documentElement.lang = currentLang;
    document.documentElement.dir = currentLang === 'en' ? 'ltr' : 'rtl';
    document.documentElement.dataset.uiLang = currentLang;
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () {
      applyLang(currentPref, { silent: true });
    });
  } else {
    applyLang(currentPref, { silent: true });
  }

  window.TQI18N = {
    apply: applyLang,
    t: translate,
    translateTree: translateTree,
    getLang: function () { return currentLang; },
    getPref: function () { return currentPref; },
    isEn: function () { return currentLang === 'en'; },
    isRtl: function () { return currentLang !== 'en'; },
    systemLang: detectSystemLang,
    DICT: DICT
  };
  window.T = translate;
})();
