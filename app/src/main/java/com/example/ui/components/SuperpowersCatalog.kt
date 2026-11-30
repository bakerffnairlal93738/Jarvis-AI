package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.automirrored.filled.PhoneForwarded
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

object SuperpowersCatalog {
    fun getAllSuperpowers(): List<SuperpowerItem> {
        return listOf(
            // 1. Wikipedia Instant Research
            SuperpowerItem(
                id = "wikipedia",
                icon = Icons.Default.Search,
                titleEn = "1. Wikipedia Instant Research",
                titleUr = "ویکیپیڈیا سے لائیو معلومات و تحقیق",
                descEn = "Performs instant encyclopedic knowledge lookup with spoken summaries.",
                descUr = "کسی بھی شخصیت یا علمی موضوع کی فوری تحقیق اور صوتی خلاصہ۔",
                samplePrompt = "search Albert Einstein on wikipedia",
                category = "Research & Intel",
                color = JarvisCyan
            ),
            // 2. Launch Any App by Name
            SuperpowerItem(
                id = "launch_app",
                icon = Icons.Default.Apps,
                titleEn = "2. Launch Any App by Name",
                titleUr = "کسی بھی ایپ کو نام سے کھولیں",
                descEn = "Voice app launcher for WhatsApp, Instagram, Chrome, Spotify, Camera, etc.",
                descUr = "واٹس ایپ، انسٹاگرام، کروم یا کوئی بھی ایپ نام لے کر کھولیں۔",
                samplePrompt = "open app WhatsApp",
                category = "JARVIS System",
                color = JarvisEmerald
            ),
            // 3. Iron Man Protocol Red / Stealth Mode
            SuperpowerItem(
                id = "stealth",
                icon = Icons.Default.Security,
                titleEn = "3. Protocol Red // Stealth Mode",
                titleUr = "پروٹوکول ریڈ (اسٹیلتھ لاک ڈاؤن)",
                descEn = "Tony Stark protocol: silences audio, engages stealth, and arms defense grid.",
                descUr = "ٹونی اسٹارک اسٹائل میں مکمل فون خاموش اور اسٹیلتھ موڈ ایکٹیویٹ۔",
                samplePrompt = "initiate protocol red",
                category = "JARVIS System",
                color = JarvisCrimson
            ),
            // 4. Volume Controller
            SuperpowerItem(
                id = "volume",
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                titleEn = "4. Volume Controller",
                titleUr = "ہارڈ ویئر والیوم کنٹرولر",
                descEn = "Sets media volume to any percentage, max volume, or mutes sound.",
                descUr = "موبائل کا والیوم صوتی حکم سے 80%، فل یا میوٹ کریں۔",
                samplePrompt = "set volume to 80 percent",
                category = "JARVIS System",
                color = JarvisElectricBlue
            ),
            // 5. Screen Brightness Adjuster
            SuperpowerItem(
                id = "brightness",
                icon = Icons.Default.Brightness6,
                titleEn = "5. Screen Brightness Adjuster",
                titleUr = "اسکرین برائٹنس ایڈجسٹر",
                descEn = "Voice-guided display brightness controls for daylight or night reading.",
                descUr = "اسکرین کی چمک اور روشنی کو اپنی ضرورت کے مطابق ایڈجسٹ کریں۔",
                samplePrompt = "set brightness to 70 percent",
                category = "JARVIS System",
                color = JarvisGold
            ),
            // 6. Wireless Controls (Wi-Fi & Bluetooth)
            SuperpowerItem(
                id = "wireless",
                icon = Icons.Default.Wifi,
                titleEn = "6. Wi-Fi & Bluetooth Controls",
                titleUr = "وائی فائی اور بلوٹوتھ کنٹرولز",
                descEn = "Fast voice shortcuts to connect or toggle Wi-Fi and Bluetooth settings.",
                descUr = "وائی فائی یا بلوٹوتھ کو صوتی کمانڈ سے فوری کنٹرول کریں۔",
                samplePrompt = "open wifi settings",
                category = "JARVIS System",
                color = JarvisCyan
            ),
            // 7. Instant Selfie & Camera Snapshot
            SuperpowerItem(
                id = "camera_snap",
                icon = Icons.Default.CameraAlt,
                titleEn = "7. Instant Selfie & Camera Snap",
                titleUr = "فوری سیلفی و کیمرہ اسنیپ",
                descEn = "Hands-free voice trigger to open camera and count down for photos.",
                descUr = "بغیر ہاتھ لگائے کیمرہ کھولیں اور آواز سے سیلفی لیں۔",
                samplePrompt = "take a selfie",
                category = "Media & Creative",
                color = JarvisPurple
            ),
            // 8. Hardware Thermal & Battery Health Audit
            SuperpowerItem(
                id = "thermal_audit",
                icon = Icons.Default.Thermostat,
                titleEn = "8. Battery & Thermal Audit",
                titleUr = "بیٹری و تھرمل ہیلتھ معائنہ",
                descEn = "Audits battery level, core Celsius temperature, and hardware health.",
                descUr = "بیٹری چارج فیصد، فون کا درجہ حرارت اور ہارڈ ویئر صحت کی رپورٹ۔",
                samplePrompt = "check device thermal health",
                category = "System & Sensors",
                color = JarvisGold
            ),
            // 9. Internet Speed & Ping Latency
            SuperpowerItem(
                id = "ping_test",
                icon = Icons.Default.Speed,
                titleEn = "9. Internet Ping & Speed Test",
                titleUr = "انٹرنیٹ پنگ و لیٹنسی ٹیسٹ",
                descEn = "Measures round-trip gateway latency in ms and evaluates connection quality.",
                descUr = "انٹرنیٹ کی رفتار اور پنگ کا ملی سیکنڈ میں درست اندازہ۔",
                samplePrompt = "check internet ping latency",
                category = "System & Sensors",
                color = JarvisCyan
            ),
            // 10. Morse Code Flashlight SOS Beacon
            SuperpowerItem(
                id = "morse_sos",
                icon = Icons.Default.FlashOn,
                titleEn = "10. Morse Code Flashlight SOS",
                titleUr = "مورس کوڈ ایس او ایس فلیش سگنل",
                descEn = "Flashes camera LED with international SOS distress signal (··· --- ···).",
                descUr = "ایمرجنسی میں فلیش لائٹ سے مورس کوڈ ایس او ایس سگنل بھیجیں۔",
                samplePrompt = "activate morse code SOS",
                category = "Security & Safety",
                color = JarvisCrimson
            ),
            // 11. Fake Rescue Call Simulator
            SuperpowerItem(
                id = "rescue_call",
                icon = Icons.AutoMirrored.Filled.PhoneCallback,
                titleEn = "11. Fake Rescue Call Simulator",
                titleUr = "فیک ریسکیو کال سمیلیٹر",
                descEn = "Triggers realistic incoming call ringtone & haptics to exit awkward meetings.",
                descUr = "کسی بھی ناپسندیدہ گفتگو سے بچنے کے لیے ایمرجنسی جعلی کال بجائیں۔",
                samplePrompt = "simulate rescue call",
                category = "Security & Safety",
                color = JarvisEmerald
            ),
            // 12. Where Am I? (GPS Telemetry)
            SuperpowerItem(
                id = "where_am_i",
                icon = Icons.Default.LocationOn,
                titleEn = "12. GPS Live Telemetry & Maps",
                titleUr = "لائیو جی پی ایس مقام و نقشہ",
                descEn = "Fetches satellite coordinates and opens current location in Google Maps.",
                descUr = "آپ کا موجودہ مقام اور لائیو میپس فوری اسکرین پر۔",
                samplePrompt = "where am i right now",
                category = "System & Sensors",
                color = JarvisElectricBlue
            ),
            // 13. Global News Headlines
            SuperpowerItem(
                id = "news_intel",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                titleEn = "13. Global News Headlines",
                titleUr = "تازہ ترین عالمی و ٹیکنالوجی خبریں",
                descEn = "Delivers spoken news digest across science, technology, and world events.",
                descUr = "ٹیکنالوجی، سائنس اور دنیا کی اہم خبروں کا صوتی خلاصہ۔",
                samplePrompt = "what are top news headlines today",
                category = "Research & Intel",
                color = JarvisCyan
            ),
            // 14. Voice Audio Memo Archiver
            SuperpowerItem(
                id = "audio_memo",
                icon = Icons.Default.Mic,
                titleEn = "14. Voice Audio Memo Archiver",
                titleUr = "وائس آڈیو میمو محفوظ کریں",
                descEn = "Records and transcribes speech into your permanent notes database.",
                descUr = "بول کر فوری میمو اور ضروری خیالات ڈیٹا بیس میں محفوظ کریں۔",
                samplePrompt = "record voice memo remember flight tickets",
                category = "Productivity & AI",
                color = JarvisPurple
            ),
            // 15. WhatsApp Voice Messenger
            SuperpowerItem(
                id = "whatsapp_direct",
                icon = Icons.AutoMirrored.Filled.Chat,
                titleEn = "15. WhatsApp Voice Messenger",
                titleUr = "واٹس ایپ صوتی میسنجر",
                descEn = "Composes and launches WhatsApp messages hands-free.",
                descUr = "واٹس ایپ پر کسی بھی نمبر یا رابطہ کو براہ راست پیغام بھیجیں۔",
                samplePrompt = "send whatsapp message to +923001234567",
                category = "Communication",
                color = JarvisEmerald
            ),
            // 16. YouTube Direct Search & Play
            SuperpowerItem(
                id = "youtube_play",
                icon = Icons.Default.PlayCircle,
                titleEn = "16. YouTube Direct Search & Play",
                titleUr = "یوٹیوب لائیو سرچ و پلے",
                descEn = "Searches and plays any video, documentary, or tutorial on YouTube.",
                descUr = "یوٹیوب پر کوئی بھی ویڈیو یا پوڈکاسٹ براہ راست سرچ کر کے چلائیں۔",
                samplePrompt = "play quantum computing on youtube",
                category = "Media & Creative",
                color = Color(0xFFFF0000)
            ),
            // 17. Calendar Event & Meeting Scheduler
            SuperpowerItem(
                id = "calendar_event",
                icon = Icons.Default.Event,
                titleEn = "17. Calendar Meeting Scheduler",
                titleUr = "کیلنڈر ایونٹ و میٹنگ شیڈولر",
                descEn = "Schedules events, appointments, and syncs reminders to Android Calendar.",
                descUr = "کیلنڈر میں نئی میٹنگ یا ایونٹ باآسانی درج کریں۔",
                samplePrompt = "schedule meeting with client tomorrow",
                category = "Productivity & AI",
                color = JarvisCyan
            ),
            // 18. Voice Alarm Clock Setter
            SuperpowerItem(
                id = "voice_alarm",
                icon = Icons.Default.Alarm,
                titleEn = "18. Voice Alarm Clock Setter",
                titleUr = "صوتی الارم کلاک سیٹر",
                descEn = "Sets precise alarms hands-free for any morning or evening hour.",
                descUr = "صبح یا شام کے کسی بھی وقت کا الارم آواز سے سیٹ کریں۔",
                samplePrompt = "set alarm for 6:30 am",
                category = "JARVIS System",
                color = JarvisGold
            ),
            // 19. Voice Countdown Timer
            SuperpowerItem(
                id = "voice_timer",
                icon = Icons.Default.Timer,
                titleEn = "19. Voice Countdown Timer",
                titleUr = "صوتی کاؤنٹ ڈاؤن ٹائمر",
                descEn = "Sets minute-precise kitchen, workout, or study timers.",
                descUr = "پڑھائی یا ورزش کے لیے منٹوں کا کاؤنٹ ڈاؤن ٹائمر لگائیں۔",
                samplePrompt = "set timer for 15 minutes",
                category = "JARVIS System",
                color = JarvisElectricBlue
            ),
            // 20. Device RAM & Storage Analyzer
            SuperpowerItem(
                id = "ram_analyzer",
                icon = Icons.Default.Memory,
                titleEn = "20. RAM & Storage Analyzer",
                titleUr = "ریم و میموری انالائزر",
                descEn = "Calculates free RAM and internal GB storage with memory hygiene report.",
                descUr = "موبائل کی دستیاب ریم اور اسٹوریج سپیس کا درست جائزہ۔",
                samplePrompt = "analyze memory and storage",
                category = "System & Sensors",
                color = JarvisEmerald
            ),
            // 21. Network IP Address Inspector
            SuperpowerItem(
                id = "ip_inspector",
                icon = Icons.Default.Router,
                titleEn = "21. IP Address & Gateway Inspector",
                titleUr = "آئی پی ایڈریس و گیٹ وے معائنہ",
                descEn = "Inspects local IPv4 network address and Wi-Fi security gateway.",
                descUr = "آپ کے نیٹ ورک کا لوکل آئی پی ایڈریس اور کنکشن تفصیلات۔",
                samplePrompt = "what is my network ip address",
                category = "System & Sensors",
                color = JarvisCyan
            ),
            // 22. Scientific Math Solver
            SuperpowerItem(
                id = "math_solver",
                icon = Icons.Default.Calculate,
                titleEn = "22. Scientific Math Solver",
                titleUr = "سائنسی ریاضیاتی کیلکولیٹر",
                descEn = "Evaluates compound arithmetic, algebra, percentages, and scientific formulas.",
                descUr = "پیچیدہ حسابی سوالات اور ضرب تقسیم کے فوری درست جوابات۔",
                samplePrompt = "calculate 450 * 25 + 1200",
                category = "Research & Intel",
                color = JarvisGold
            ),
            // 23. Voice Persona Modulation
            SuperpowerItem(
                id = "persona_mod",
                icon = Icons.Default.RecordVoiceOver,
                titleEn = "23. Voice Persona Modulation",
                titleUr = "وائس پرسونا و آواز ماڈیولیشن",
                descEn = "Switches vocal synthesis between British Jarvis, Friday AI, and Deep Bass.",
                descUr = "جاروس، فرائیڈے، یا روبوٹک آواز کے انداز میں تبدیلی۔",
                samplePrompt = "change voice persona to Friday AI",
                category = "JARVIS System",
                color = JarvisPurple
            ),
            // 24. Good Morning JARVIS Protocol
            SuperpowerItem(
                id = "morning_intel",
                icon = Icons.Default.WbSunny,
                titleEn = "24. Good Morning Stark Protocol",
                titleUr = "صبح بخیر اسٹارک بریفنگ",
                descEn = "Complete morning briefing: time, date, battery status, and pending notes.",
                descUr = "صبح کی مکمل جامع بریفنگ: تاریخ، وقت، بیٹری، اور اہم نوٹس۔",
                samplePrompt = "good morning jarvis give me daily intel",
                category = "JARVIS System",
                color = JarvisGold
            ),
            // 25. Multilingual Live Interpreter
            SuperpowerItem(
                id = "live_interpreter",
                icon = Icons.Default.Translate,
                titleEn = "25. Multilingual Interpreter",
                titleUr = "لائیو کثیر لسانی مترجم",
                descEn = "Instant translation between Urdu, English, Punjabi, Hindi, and Arabic.",
                descUr = "اردو، انگریزی، پنجابی، ہندی، اور عربی میں فوری لائیو ترجمہ۔",
                samplePrompt = "translate how are you into urdu",
                category = "Research & Intel",
                color = JarvisCyan
            ),
            // 26. Instant QR Code Generator
            SuperpowerItem(
                id = "qr_generator",
                icon = Icons.Default.QrCode,
                titleEn = "26. Instant QR Code Generator",
                titleUr = "فوری کیو آر کوڈ جنریٹر",
                descEn = "Generates scannable QR codes for links, text, contacts, and Wi-Fi.",
                descUr = "کسی بھی ویب سائٹ لنک یا ٹیکسٹ کا فوری اسکین ایبل کیو آر بنائیں۔",
                samplePrompt = "generate QR code for https://google.com",
                category = "Productivity & AI",
                color = JarvisEmerald
            ),
            // 27. Do Not Disturb Focus Mode
            SuperpowerItem(
                id = "dnd_mode",
                icon = Icons.Default.DoNotDisturb,
                titleEn = "27. Do Not Disturb Focus Mode",
                titleUr = "ڈو ناٹ ڈسٹرب فوکس موڈ",
                descEn = "Mutes notifications and engages Zen priority focus mode for distraction-free work.",
                descUr = "تمام غیر ضروری نوٹیفکیشنز بند کر کے فل فوکس موڈ آن کریں۔",
                samplePrompt = "turn on do not disturb",
                category = "Productivity & AI",
                color = JarvisCrimson
            ),
            // 28. Rambler Speech-to-Text Polisher
            SuperpowerItem(
                id = "rambler_polish",
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                titleEn = "28. Rambler Speech Polisher",
                titleUr = "بکھرے خیالات کو نفیس میمو بنائیں",
                descEn = "Turns casual unorganized voice ramblings into structured executive memos.",
                descUr = "آپ کے بولے گئے بکھرے ہوئے جملوں کو صاف ستھرے پوائنٹس میں ڈھالیں۔",
                samplePrompt = "polish memo basically we need to upgrade the servers asap",
                category = "Productivity & AI",
                color = JarvisCyan
            ),
            // 29. Lexicon Dictionary & Synonyms
            SuperpowerItem(
                id = "lexicon_dict",
                icon = Icons.AutoMirrored.Filled.Subject,
                titleEn = "29. Dictionary & Synonyms",
                titleUr = "لغت، معنی و ہم معنی الفاظ",
                descEn = "Comprehensive definitions, etymology, and contextual synonyms.",
                descUr = "کسی بھی لفظ کی مکمل تشریح اور متبادل مترادفات۔",
                samplePrompt = "define intelligence and give synonyms",
                category = "Research & Intel",
                color = JarvisElectricBlue
            ),
            // 30. Random Decision Coin & Dice
            SuperpowerItem(
                id = "coin_dice",
                icon = Icons.Default.Casino,
                titleEn = "30. Random Decision Coin & Dice",
                titleUr = "سکہ اچھالیں و ڈائس رولر",
                descEn = "Neutral random decision maker: heads/tails toss or 6-sided dice roll.",
                descUr = "فیصلہ سازی کے لیے سکہ اچھالیں یا ڈائس رول کریں۔",
                samplePrompt = "flip a coin for decision",
                category = "JARVIS System",
                color = JarvisGold
            ),

            // 50 NEW SUPERPOWERS (Features 31 to 80):

            // 31. Currency Converter & Live Exchange Rates
            SuperpowerItem(
                id = "currency_converter",
                icon = Icons.Default.CurrencyExchange,
                titleEn = "31. Currency Converter & Live Rates",
                titleUr = "کرنسی کنورٹر و لائیو ریٹس",
                descEn = "Real-time exchange conversion between USD, PKR, INR, EUR, GBP, AED, SAR.",
                descUr = "ڈالر، روپے، یورو اور ریال کی لائیو قیمتیں اور صوتی تبادلہ۔",
                samplePrompt = "convert 100 USD to PKR",
                category = "Finance & Commerce",
                color = JarvisEmerald
            ),
            // 32. Unit & Metric Converter
            SuperpowerItem(
                id = "unit_converter",
                icon = Icons.Default.Straighten,
                titleEn = "32. Unit & Metric Converter",
                titleUr = "پیمائش و میٹرک کنورٹر",
                descEn = "Converts miles to km, pounds to kg, Celsius to Fahrenheit, and litres.",
                descUr = "میل، کلومیٹر، پاؤنڈ اور ڈگری سینٹی گریڈ کی درست پیمائشی تبدیلی۔",
                samplePrompt = "convert 50 miles to km",
                category = "Research & Intel",
                color = JarvisCyan
            ),
            // 33. World Clock & Timezone Explorer
            SuperpowerItem(
                id = "world_clock",
                icon = Icons.Default.Schedule,
                titleEn = "33. World Clock & Timezones",
                titleUr = "عالمی گھڑی و ٹائم زونز",
                descEn = "Inspects local time in London, New York, Tokyo, Dubai, Karachi, and Sydney.",
                descUr = "دنیا کے کسی بھی بڑے شہر کا موجودہ وقت اور ٹائم زون معلوم کریں۔",
                samplePrompt = "what is the time in New York right now",
                category = "Research & Intel",
                color = JarvisElectricBlue
            ),
            // 34. Secure Password & Passphrase Generator
            SuperpowerItem(
                id = "password_gen",
                icon = Icons.Default.Password,
                titleEn = "34. Secure Password Generator",
                titleUr = "محفوظ پاس ورڈ جنریٹر",
                descEn = "Creates cryptographically strong passphrases and copies them to clipboard.",
                descUr = "ایک انتہائی مضبوط اور غیر متوقع پاس ورڈ تیار کر کے کاپی کریں۔",
                samplePrompt = "generate secure password",
                category = "Security & Safety",
                color = JarvisCrimson
            ),
            // 35. AI Email Draft Composer
            SuperpowerItem(
                id = "email_composer",
                icon = Icons.Default.MailOutline,
                titleEn = "35. AI Email Draft Composer",
                titleUr = "اے آئی ای میل ڈرافٹ کمپوزر",
                descEn = "Drafts formal corporate or client emails and opens them in your mail app.",
                descUr = "پیشہ ورانہ خط یا ای میل لکھوا کر ای میل ایپ میں کھولیں۔",
                samplePrompt = "draft an email regarding project milestones",
                category = "Productivity & AI",
                color = JarvisCyan
            ),
            // 36. AI Code Explainer & Debugger
            SuperpowerItem(
                id = "code_debugger",
                icon = Icons.Default.Code,
                titleEn = "36. Code Explainer & Debugger",
                titleUr = "کوڈ ڈیبگر و حل فراہم کنندہ",
                descEn = "Analyzes software bugs and suggests precise Kotlin, Python, and JS fixes.",
                descUr = "پروگرامنگ کی غلطیاں پکڑیں اور فوری حل حاصل کریں۔",
                samplePrompt = "debug ConcurrentModificationException in list",
                category = "Productivity & AI",
                color = JarvisPurple
            ),
            // 37. Nutrition & Calorie Estimator
            SuperpowerItem(
                id = "nutrition_estimator",
                icon = Icons.Default.Fastfood,
                titleEn = "37. Nutrition & Calorie Estimator",
                titleUr = "غذائیت و کیلوریز تخمینہ کار",
                descEn = "Estimates macros, protein, carbs, and calories for common foods and meals.",
                descUr = "کھانے میں موجود کیلوریز، پروٹین اور کاربوہائیڈریٹ کی معلومات۔",
                samplePrompt = "estimate calories in Chicken Biryani",
                category = "Health & Lifestyle",
                color = JarvisGold
            ),
            // 38. Workout & Fitness Reps Coach
            SuperpowerItem(
                id = "fitness_coach",
                icon = Icons.Default.FitnessCenter,
                titleEn = "38. Workout & Reps Coach",
                titleUr = "ورک آؤٹ و فٹنس کوچ",
                descEn = "Counts reps, paces cadence, and guides pushups, squats, and core exercises.",
                descUr = "پش اپس اور ورزش کے دوران کاؤنٹنگ اور موٹیویشنل کوچنگ۔",
                samplePrompt = "start pushups workout 15 reps",
                category = "Health & Lifestyle",
                color = JarvisEmerald
            ),
            // 39. Daily Water Hydration Tracker
            SuperpowerItem(
                id = "hydration_tracker",
                icon = Icons.Default.WaterDrop,
                titleEn = "39. Water Hydration Tracker",
                titleUr = "روزانہ پانی پینے کا ٹریکر",
                descEn = "Logs water intake in milliliters and archives daily hydration history.",
                descUr = "پانی پینے کا ریکارڈ رکھیں اور صحت مند ہائیڈریشن برقرار رکھیں۔",
                samplePrompt = "log 250 ml water intake",
                category = "Health & Lifestyle",
                color = JarvisCyan
            ),
            // 40. Flight Status & Airport Tracker
            SuperpowerItem(
                id = "flight_tracker",
                icon = Icons.Default.FlightTakeoff,
                titleEn = "40. Flight Radar & Status Tracker",
                titleUr = "فلائٹ ریڈار و اسٹیٹس ٹریکر",
                descEn = "Tracks flight departure times, delays, gates, and real-time flight paths.",
                descUr = "کسی بھی پرواز کا نمبر بتا کر لائیو ریڈار اور اوقات چیک کریں۔",
                samplePrompt = "track flight EK600",
                category = "Travel & Navigation",
                color = JarvisElectricBlue
            ),
            // 41. Package & Courier Tracking
            SuperpowerItem(
                id = "courier_tracker",
                icon = Icons.Default.LocalShipping,
                titleEn = "41. Universal Package Tracker",
                titleUr = "پارسل و کوریئر ٹریکر",
                descEn = "Tracks shipments across FedEx, DHL, TCS, and postal services by tracking ID.",
                descUr = "کوریئر ٹریکنگ نمبر سے اپنے پارسل کی ترسیل معلوم کریں۔",
                samplePrompt = "track package shipment",
                category = "Finance & Commerce",
                color = JarvisGold
            ),
            // 42. Ambient Decibel Sound Meter
            SuperpowerItem(
                id = "decibel_meter",
                icon = Icons.Default.MicExternalOn,
                titleEn = "42. Ambient Decibel Noise Meter",
                titleUr = "شور و آواز کی شدت کا ڈیسیبل میٹر",
                descEn = "Measures acoustic room decibels and advises on quiet vs loud environments.",
                descUr = "کمرے یا محفل میں آواز کے شور کی سطح کا معائنہ کریں۔",
                samplePrompt = "check room noise in decibels",
                category = "System & Sensors",
                color = JarvisCyan
            ),
            // 43. White Noise & Sleep Ambience
            SuperpowerItem(
                id = "white_noise",
                icon = Icons.Default.Bedtime,
                titleEn = "43. White Noise & Sleep Sounds",
                titleUr = "نیند کے لیے پرسکون ایمبینٹ آوازیں",
                descEn = "Plays soothing rain, binaural waves, and brown noise for deep restful sleep.",
                descUr = "بارش اور لہروں کی پرسکون آوازوں کے ساتھ نیند اور دھیان کو بہتر بنائیں۔",
                samplePrompt = "play rain white noise for sleep",
                category = "Health & Lifestyle",
                color = JarvisPurple
            ),
            // 44. Pomodoro Focus Interval Coach
            SuperpowerItem(
                id = "pomodoro_coach",
                icon = Icons.Default.HourglassTop,
                titleEn = "44. Pomodoro Focus Interval Coach",
                titleUr = "پومودورو فوکس سیشن کوچ",
                descEn = "Initiates 25-minute deep focus sprints with automated rest interval timers.",
                descUr = "بغیر کسی خلل کے 25 منٹ کی گہری محنت اور پڑھائی کا بلاک۔",
                samplePrompt = "start 25 minute pomodoro focus",
                category = "Productivity & AI",
                color = JarvisCrimson
            ),
            // 45. Smart Clipboard Voice Reader
            SuperpowerItem(
                id = "clipboard_reader",
                icon = Icons.Default.ContentPaste,
                titleEn = "45. Smart Clipboard Voice Reader",
                titleUr = "کلپ بورڈ آواز سے پڑھیں",
                descEn = "Reads copied text aloud and summarizes formatted articles directly.",
                descUr = "کاپی کیے گئے متن کو آواز میں سنیں اور اس کا جائزہ لیں۔",
                samplePrompt = "read my clipboard content",
                category = "Productivity & AI",
                color = JarvisCyan
            ),
            // 46. Wi-Fi QR Code Share Card
            SuperpowerItem(
                id = "wifi_qr_share",
                icon = Icons.Default.QrCode2,
                titleEn = "46. Wi-Fi QR Connect Card",
                titleUr = "وائی فائی کنیکٹ کیو آر کارڈ",
                descEn = "Generates guest Wi-Fi QR codes so friends can scan and connect instantly.",
                descUr = "مہمانوں کے لیے بغیر پاس ورڈ بتائے وائی فائی جوائن کیو آر بنائیں۔",
                samplePrompt = "generate wifi qr code for guests",
                category = "System & Sensors",
                color = JarvisEmerald
            ),
            // 47. Speed Reading & WPM Analyzer
            SuperpowerItem(
                id = "speed_reading",
                icon = Icons.Default.AutoStories,
                titleEn = "47. Speed Reading WPM Analyzer",
                titleUr = "اسپیڈ ریڈنگ و الفاظ کی رفتار",
                descEn = "Calculates word count and estimated reading time at rapid comprehension speeds.",
                descUr = "کسی بھی طویل مضمون کے الفاظ اور مطالعہ کے وقت کا حساب۔",
                samplePrompt = "analyze reading time for this text",
                category = "Productivity & AI",
                color = JarvisElectricBlue
            ),
            // 48. AI Grammar & Tone Enhancer
            SuperpowerItem(
                id = "grammar_enhancer",
                icon = Icons.Default.Spellcheck,
                titleEn = "48. AI Grammar & Tone Enhancer",
                titleUr = "گرامر و شائستہ لہجہ بہتر ساز",
                descEn = "Polishes informal messages into executive, polite, and persuasive communication.",
                descUr = "اپنے عام پیغامات کو مہذب، باوقار اور پیشہ ورانہ انداز میں بدلیں۔",
                samplePrompt = "polish my message tone to professional",
                category = "Communication",
                color = JarvisPurple
            ),
            // 49. Daily Habit & Streak Builder
            SuperpowerItem(
                id = "habit_streaks",
                icon = Icons.Default.Whatshot,
                titleEn = "49. Habit & Streak Builder",
                titleUr = "روزمرہ عادت و اسٹریک ٹریکر",
                descEn = "Tracks workout, reading, and coding routines with continuous streak counts.",
                descUr = "اپنی مثبت عادات کی اسٹریک برقرار رکھیں اور کامیابیاں لاگ کریں۔",
                samplePrompt = "mark habit complete for today",
                category = "Productivity & AI",
                color = JarvisGold
            ),
            // 50. Bill & Tip Splitter Calculator
            SuperpowerItem(
                id = "bill_splitter",
                icon = Icons.Default.CallSplit,
                titleEn = "50. Bill & Tip Splitter",
                titleUr = "بل تقسیم کار و ٹپ کیلکولیٹر",
                descEn = "Splits restaurant or shared bills across groups with customizable tip percentages.",
                descUr = "کھانے پینے کا بل دوستوں میں فی کس تقسیم کریں اور ٹپ کا حساب لگائیں۔",
                samplePrompt = "split 5000 bill across 4 people with 10 percent tip",
                category = "Finance & Commerce",
                color = JarvisEmerald
            ),
            // 51. Smart Travel Packing Checklist
            SuperpowerItem(
                id = "packing_checklist",
                icon = Icons.Default.Luggage,
                titleEn = "51. Smart Travel Packing List",
                titleUr = "سفر کی تیاری و پیکنگ لسٹ",
                descEn = "Tailors packing checklists for business, vacations, winter trips, and hikes.",
                descUr = "سفر پر جانے سے پہلے ضروری اشیاء اور گیجٹس کی مکمل چیک لسٹ۔",
                samplePrompt = "create packing list for business trip",
                category = "Travel & Navigation",
                color = JarvisCyan
            ),
            // 52. Voice Teleprompter Pacer
            SuperpowerItem(
                id = "teleprompter",
                icon = Icons.Default.SpeakerNotes,
                titleEn = "52. Voice Teleprompter & Pacer",
                titleUr = "صوتی ٹیلی پرامپٹر و تقریری رہنما",
                descEn = "Guides public speeches with paced words-per-minute delivery and cadence.",
                descUr = "تقریر اور پریزنٹیشن کے لیے مناسب رفتار اور الفاظ کے وقفے کی مشق۔",
                samplePrompt = "activate teleprompter mode for keynote",
                category = "Productivity & AI",
                color = JarvisPurple
            ),
            // 53. Language Pronunciation Tutor
            SuperpowerItem(
                id = "pronunciation_tutor",
                icon = Icons.Default.RecordVoiceOver,
                titleEn = "53. Pronunciation & Accent Tutor",
                titleUr = "غیر ملکی زبان کے درست تلفظ کا استاد",
                descEn = "Teaches authentic phrases and pronunciation in French, Spanish, German, and Arabic.",
                descUr = "نئی زبانوں کے درست تلفظ اور روانی کی صوتی تربیت۔",
                samplePrompt = "how to pronounce good morning in spanish",
                category = "Research & Intel",
                color = JarvisElectricBlue
            ),
            // 54. Car Parking GPS Pin & Walking Guide
            SuperpowerItem(
                id = "car_parking",
                icon = Icons.Default.DirectionsCar,
                titleEn = "54. Car Parking Location Pin",
                titleUr = "گاڑی کی پارکنگ کا مقام محفوظ کریں",
                descEn = "Pins current parking spot and provides walking route directions back to your vehicle.",
                descUr = "مال یا پارکنگ لاٹ میں گاڑی کھڑی کرنے کی جگہ یاد رکھیں اور واپس پہنچیں۔",
                samplePrompt = "remember my car parking location basement 2",
                category = "Travel & Navigation",
                color = JarvisGold
            ),
            // 55. Quick Expense & Budget Logger
            SuperpowerItem(
                id = "expense_logger",
                icon = Icons.Default.AccountBalanceWallet,
                titleEn = "55. Quick Expense & Budget Log",
                titleUr = "روزانہ اخراجات و بجٹ لاگ",
                descEn = "Logs daily expenditures for fuel, groceries, and dining directly to vault.",
                descUr = "پیٹرول، گروسری اور شاپنگ کے اخراجات بول کر فوری درج کریں۔",
                samplePrompt = "log expense 2500 for petrol",
                category = "Finance & Commerce",
                color = JarvisEmerald
            ),
            // 56. Spaced Repetition Knowledge Quiz
            SuperpowerItem(
                id = "knowledge_quiz",
                icon = Icons.Default.Quiz,
                titleEn = "56. Spaced Repetition Trivia Quiz",
                titleUr = "علمی کوئز و فلیش کارڈز",
                descEn = "Voice-driven flashcard questions across science, history, geography, and tech.",
                descUr = "سائنس، تاریخ اور جنرل نالج کے دلچسپ صوتی سوال و جواب۔",
                samplePrompt = "quiz me with a flashcard",
                category = "Research & Intel",
                color = JarvisCyan
            ),
            // 57. Recipe & Ingredient Substitutions
            SuperpowerItem(
                id = "recipe_substitute",
                icon = Icons.Default.RestaurantMenu,
                titleEn = "57. Recipe Ingredient Substitutes",
                titleUr = "کھانے کے اجزاء کے متبادل",
                descEn = "Finds smart cooking replacements for buttermilk, eggs, heavy cream, and spices.",
                descUr = "باورچی خانے میں کسی چیز کی کمی پر فوری متبادل جز معلوم کریں۔",
                samplePrompt = "what is a substitute for buttermilk in baking",
                category = "Health & Lifestyle",
                color = JarvisGold
            ),
            // 58. Box Breathing & Stress Relief Coach
            SuperpowerItem(
                id = "box_breathing",
                icon = Icons.Default.Air,
                titleEn = "58. Box Breathing Stress Relief",
                titleUr = "پرسکون باکس بریتھنگ ورزش",
                descEn = "4-4-4-4 Navy SEAL breathing technique with synchronized haptic relaxation pulses.",
                descUr = "پریشانی اور گھبراہٹ دور کرنے کے لیے 4 سیکنڈ سانس کی منظم مشق۔",
                samplePrompt = "start box breathing exercise",
                category = "Health & Lifestyle",
                color = JarvisCyan
            ),
            // 59. Emergency Medical ICE Card
            SuperpowerItem(
                id = "medical_ice",
                icon = Icons.Default.MedicalServices,
                titleEn = "59. Emergency Medical ICE Card",
                titleUr = "ہنگامی طبی معلومات و کارڈ",
                descEn = "Displays blood group, allergies, and emergency contact for first responders.",
                descUr = "خون کا گروپ، الرجی اور ایمرجنسی رابطے کی تفصیلات کا اسکرین کارڈ۔",
                samplePrompt = "show emergency medical card",
                category = "Security & Safety",
                color = JarvisCrimson
            ),
            // 60. TL;DR Text & Article Summarizer
            SuperpowerItem(
                id = "text_summarizer",
                icon = Icons.Default.Summarize,
                titleEn = "60. TL;DR Document Summarizer",
                titleUr = "طویل مضامین کا تین نکات میں خلاصہ",
                descEn = "Extracts key takeaways and synthesizes long documents into three bullets.",
                descUr = "بڑے مضامین، شرائط یا رپورٹ کا تین اہم نکات میں فوری نچوڑ۔",
                samplePrompt = "summarize quantum computing breakthrough",
                category = "Research & Intel",
                color = JarvisElectricBlue
            ),
            // 61. Smart Meeting Minutes Generator
            SuperpowerItem(
                id = "meeting_minutes",
                icon = Icons.Default.AssignmentTurnedIn,
                titleEn = "61. Smart Meeting Minutes",
                titleUr = "میٹنگ منٹس و فیصلوں کا ریکارڈ",
                descEn = "Structures discussions into decisions, deadlines, and designated action items.",
                descUr = "میٹنگ کے اہم فیصلوں اور آئندہ کے کاموں کی واضح فہرست بنائیں۔",
                samplePrompt = "generate meeting minutes for sprint planning",
                category = "Productivity & AI",
                color = JarvisCyan
            ),
            // 62. Night Shield & Eye Comfort Mode
            SuperpowerItem(
                id = "night_shield",
                icon = Icons.Default.NightsStay,
                titleEn = "62. Night Shield & Eye Comfort",
                titleUr = "نائٹ شیلڈ و آنکھوں کی حفاظت",
                descEn = "Engages warm display tone and reduces blue light radiation for late night work.",
                descUr = "رات کے وقت نیلی روشنی کم کر کے آنکھوں کے لیے پرسکون ڈسپلے۔",
                samplePrompt = "turn on night light eye comfort",
                category = "System & Sensors",
                color = JarvisGold
            ),
            // 63. Mobile Hotspot Quick Assistant
            SuperpowerItem(
                id = "hotspot_toggle",
                icon = Icons.Default.WifiTethering,
                titleEn = "63. Hotspot & Tethering Shortcut",
                titleUr = "ہاٹ اسپاٹ و ٹیتھرنگ کنٹرول",
                descEn = "Fast launcher to share cellular data with laptops and companion devices.",
                descUr = "لیپ ٹاپ کے ساتھ انٹرنیٹ شیئر کرنے کے لیے ہاٹ اسپاٹ فوراً کھولیں۔",
                samplePrompt = "open mobile hotspot controls",
                category = "System & Sensors",
                color = JarvisCyan
            ),
            // 64. Podcast & Audio Bookmark
            SuperpowerItem(
                id = "podcast_bookmark",
                icon = Icons.Default.BookmarkBorder,
                titleEn = "64. Podcast & Audio Bookmarker",
                titleUr = "پوڈکاسٹ ٹائم اسٹیمپ بک مارک",
                descEn = "Saves timestamp position and episode title into your personal notes.",
                descUr = "پوڈکاسٹ یا آڈیو بک کا منٹ اور سیکنڈ بعد کے لیے محفوظ کریں۔",
                samplePrompt = "bookmark podcast episode at 1 hour 24 minutes",
                category = "Media & Creative",
                color = JarvisPurple
            ),
            // 65. Plant Care & Watering Reminders
            SuperpowerItem(
                id = "plant_care",
                icon = Icons.Default.Yard,
                titleEn = "65. Plant Care Botanical Guide",
                titleUr = "پودوں کی دیکھ بھال و پانی کا شیڈول",
                descEn = "Identifies optimal watering frequencies, sunlight, and botanical tips.",
                descUr = "گھریلو پودوں کو پانی دینے اور روشنی کے درست طریقے کی رہنمائی۔",
                samplePrompt = "how often should i water my monstera plant",
                category = "Health & Lifestyle",
                color = JarvisEmerald
            ),
            // 66. Pet Care & Activity Logger
            SuperpowerItem(
                id = "pet_logger",
                icon = Icons.Default.Pets,
                titleEn = "66. Pet Care & Feeding Log",
                titleUr = "پالتو جانوروں کی خوراک و دیکھ بھال",
                descEn = "Logs pet meal times, walks, and veterinary medicine schedules.",
                descUr = "بلی یا کتے کے کھانے اور دوائی کے اوقات کا باقاعدہ لاگ۔",
                samplePrompt = "log pet feeding for Buddy",
                category = "Health & Lifestyle",
                color = JarvisGold
            ),
            // 67. Digital Wellbeing Screen Detox
            SuperpowerItem(
                id = "digital_wellbeing",
                icon = Icons.Default.PhoneAndroid,
                titleEn = "67. Digital Wellbeing Screen Detox",
                titleUr = "ڈیجیٹل ویل بیئنگ و اسکرین وقفہ",
                descEn = "Launches screen time analytics and encourages mindful phone pauses.",
                descUr = "اسکرین کے استعمال کا وقت دیکھیں اور ڈیجیٹل ڈیٹاکس کا شیڈول بنائیں۔",
                samplePrompt = "check digital wellbeing and screen time",
                category = "Health & Lifestyle",
                color = JarvisElectricBlue
            ),
            // 68. Daily Stoic Motivation Quote
            SuperpowerItem(
                id = "daily_quote",
                icon = Icons.Default.FormatQuote,
                titleEn = "68. Daily Stoic Motivation Quote",
                titleUr = "روزانہ تحریک و حکمت کا قول",
                descEn = "Vocal performance of inspiring wisdom from history's profound thinkers.",
                descUr = "دن کا آغاز تاریخ کے عظیم مفکرین کے باوقار اقوال زریں کے ساتھ۔",
                samplePrompt = "give me daily motivational quote",
                category = "JARVIS System",
                color = JarvisGold
            ),
            // 69. Major Event Countdown Tracker
            SuperpowerItem(
                id = "event_countdown",
                icon = Icons.Default.Celebration,
                titleEn = "69. Event Countdown Tracker",
                titleUr = "اہم تقریب و تہوار کا کاؤنٹ ڈاؤن",
                descEn = "Tracks days, hours, and milestones until birthdays, exams, or New Year.",
                descUr = "سالگرہ، امتحان یا عید کے دن اور گھنٹوں کا لائیو کاؤنٹ ڈاؤن۔",
                samplePrompt = "start countdown for New Year",
                category = "Productivity & AI",
                color = JarvisPurple
            ),
            // 70. Optimal Sleep Cycle Calculator
            SuperpowerItem(
                id = "sleep_calculator",
                icon = Icons.Default.AlarmOn,
                titleEn = "70. 90-Min REM Sleep Calculator",
                titleUr = "90 منٹ نیند سائیکل و بیداری کیلکولیٹر",
                descEn = "Calculates exact wakeup hours aligned with 90-minute natural REM cycles.",
                descUr = "تھکن سے بچنے کے لیے سونے کے بعد بیدار ہونے کے بہترین اوقات۔",
                samplePrompt = "calculate best sleep cycle if i sleep now",
                category = "Health & Lifestyle",
                color = JarvisCyan
            ),
            // 71. Speed Dial & Emergency One-Tap
            SuperpowerItem(
                id = "speed_dial",
                icon = Icons.AutoMirrored.Filled.PhoneForwarded,
                titleEn = "71. One-Tap Speed Dial Caller",
                titleUr = "ایک آواز پر فوری فون کال",
                descEn = "Quickly initiates direct phone calls to favored contacts or family members.",
                descUr = "والدین یا دوستوں کو ایک ہی آواز میں فوری کال ملائیں۔",
                samplePrompt = "speed dial call to Home",
                category = "Communication",
                color = JarvisEmerald
            ),
            // 72. Personal Safety Whistle & Siren
            SuperpowerItem(
                id = "safety_siren",
                icon = Icons.Default.NotificationsActive,
                titleEn = "72. Personal Safety Whistle Siren",
                titleUr = "ہنگامی ذاتی سیفٹی سائرن و الرٹ",
                descEn = "Produces high-intensity pulsing audio and haptic alerts for personal defense.",
                descUr = "کسی بھی خطرے کے وقت توجہ حاصل کرنے کے لیے بلند ہنگامی سائرن۔",
                samplePrompt = "sound emergency safety siren",
                category = "Security & Safety",
                color = JarvisCrimson
            ),
            // 73. Ambient Color Mood Light
            SuperpowerItem(
                id = "mood_light",
                icon = Icons.Default.Lightbulb,
                titleEn = "73. Ambient Color Mood Lamp",
                titleUr = "ایمبینٹ رنگین موڈ لائٹ",
                descEn = "Transforms the screen into a soothing neon amber, cyber cyan, or magenta lamp.",
                descUr = "پرسکون ماحول کے لیے اسکرین کو نائٹ لیمپ میں تبدیل کریں۔",
                samplePrompt = "turn on ambient cyan mood lamp",
                category = "Health & Lifestyle",
                color = JarvisCyan
            ),
            // 74. Astronomy & Sky Stargazing Intel
            SuperpowerItem(
                id = "sky_intel",
                icon = Icons.Default.Brightness2,
                titleEn = "74. Astronomy & Space Intel",
                titleUr = "فلکیاتی معلومات و چاند کی صورتحال",
                descEn = "Reports current moon phases, planetary alignments, and meteor shower forecasts.",
                descUr = "چاند کے مراحل، سیاروں اور رات کے آسمان کا سائنسی احوال۔",
                samplePrompt = "what is the current moon phase and astronomy intel",
                category = "Research & Intel",
                color = JarvisElectricBlue
            ),
            // 75. Voice Rhyme & Lyric Assistant
            SuperpowerItem(
                id = "rhyme_assistant",
                icon = Icons.Default.MusicNote,
                titleEn = "75. Voice Rhyme & Song Assistant",
                titleUr = "ہم قافیہ الفاظ و شاعری کا معاون",
                descEn = "Finds rhythmically matching rhymes for songwriters, poets, and rappers.",
                descUr = "شاعری اور نغمہ نگاری کے لیے بہترین ہم قافیہ و ہم وزن الفاظ۔",
                samplePrompt = "find rhymes for the word bright",
                category = "Media & Creative",
                color = JarvisPurple
            ),
            // 76. Bluetooth Peripherals Battery Check
            SuperpowerItem(
                id = "bt_battery_check",
                icon = Icons.Default.BluetoothAudio,
                titleEn = "76. Bluetooth Peripherals Battery",
                titleUr = "بلوٹوتھ ہیڈسیٹ و ایئربڈز بیٹری",
                descEn = "Reports battery percentage for connected earbuds, case, and external speakers.",
                descUr = "کنیکٹڈ بلوٹوتھ ہیڈفون یا گھڑی کی بیٹری کی صورتحال۔",
                samplePrompt = "check bluetooth earbuds battery",
                category = "System & Sensors",
                color = JarvisCyan
            ),
            // 77. Crypto & Precious Metals Ticker
            SuperpowerItem(
                id = "crypto_ticker",
                icon = Icons.Default.TrendingUp,
                titleEn = "77. Crypto & Gold Market Ticker",
                titleUr = "کرپٹو، بٹ کوائن و سونے کے ریٹس",
                descEn = "Live updates on Bitcoin, Ethereum, Gold ounce prices, and market momentum.",
                descUr = "بٹ کوائن اور سونے کی مارکیٹ کی تازہ ترین صورتحال۔",
                samplePrompt = "what is the latest Bitcoin market price",
                category = "Finance & Commerce",
                color = JarvisGold
            ),
            // 78. Master Universal Sound Mute
            SuperpowerItem(
                id = "master_mute",
                icon = Icons.Default.VolumeMute,
                titleEn = "78. Master Universal Sound Mute",
                titleUr = "مکمل سسٹم خاموشی (ماسٹر میوٹ)",
                descEn = "Instantly silences media, ringers, and system alerts with zero button presses.",
                descUr = "ایک ہی لمحے میں میڈیا، رنگر اور تمام آوازیں مکمل طور پر بند کریں۔",
                samplePrompt = "mute all device sound",
                category = "JARVIS System",
                color = JarvisCrimson
            ),
            // 79. Airplane Flight Mode Assistant
            SuperpowerItem(
                id = "flight_mode_assistant",
                icon = Icons.Default.AirplanemodeActive,
                titleEn = "79. Airplane Mode Fast Assistant",
                titleUr = "فلائٹ موڈ فوری اسسٹنٹ",
                descEn = "Fast launcher to flight mode settings for battery conservation and flights.",
                descUr = "سفر سے پہلے تمام ریڈیوز بند کرنے کے لیے فلائٹ موڈ کنٹرولز۔",
                samplePrompt = "open airplane mode controls",
                category = "JARVIS System",
                color = JarvisElectricBlue
            ),
            // 80. JARVIS Full System Self-Diagnostic
            SuperpowerItem(
                id = "jarvis_diagnostic",
                icon = Icons.Default.CheckCircle,
                titleEn = "80. JARVIS Full System Diagnostic",
                titleUr = "مکمل جاروس سسٹم سیلف ڈائیگنوسٹک",
                descEn = "Comprehensive sweep: battery, thermal sensors, memory, and Gemini engine status.",
                descUr = "تمام سسٹم سینسرز، ریم، بیٹری اور جیمنائی ماڈل کی مکمل خودکار جانچ۔",
                samplePrompt = "run full jarvis system self diagnostic",
                category = "JARVIS System",
                color = JarvisCyan
            ),
            // 81. Long-Term Personal Memory Vault
            SuperpowerItem(
                id = "personal_memory",
                icon = Icons.Default.Psychology,
                titleEn = "81. Long-Term Personal Memory",
                titleUr = "طویل مدتی ذاتی یادداشت والٹ",
                descEn = "Remembers your name, preferences, projects, and habits permanently in Room DB.",
                descUr = "آپ کا نام، پسند، پروجیکٹس اور عادات روم ڈیٹا بیس میں مستقل یاد رکھتا ہے۔",
                samplePrompt = "remember that I am an Android developer",
                category = "Productivity & AI",
                color = JarvisPurple
            ),
            // 82. Active Screen Reader & Summarizer
            SuperpowerItem(
                id = "screen_reader",
                icon = Icons.Default.ScreenshotMonitor,
                titleEn = "82. Active Screen Context Reader",
                titleUr = "لائیو اسکرین ریڈر و خلاصہ نگار",
                descEn = "Reads visible text across active Android windows hands-free via Accessibility.",
                descUr = "اسکرین پر موجود متن کو آواز سے پڑھ کر اہم نکات کا خلاصہ بیان کرتا ہے۔",
                samplePrompt = "read my screen",
                category = "JARVIS System",
                color = JarvisCyan
            ),
            // 83. YouTube Video Link & Topic Summarizer
            SuperpowerItem(
                id = "youtube_summarizer",
                icon = Icons.Default.OndemandVideo,
                titleEn = "83. YouTube Video Link Summarizer",
                titleUr = "یوٹیوب ویڈیو لنک و خلاصہ انسپکٹر",
                descEn = "Inspects YouTube video links for title/channel metadata or summarizes AI topics.",
                descUr = "یوٹیوب ویڈیو کا عنوان، چینل اور اہم نکات فوری تلاش کر کے بتاتا ہے۔",
                samplePrompt = "summarize youtube video jarvis personal assistant",
                category = "Research & Intel",
                color = Color(0xFFFF4040)
            ),
            // 84. Live Hardware System Telemetry Monitor
            SuperpowerItem(
                id = "system_telemetry",
                icon = Icons.Default.DeveloperBoard,
                titleEn = "84. Live System Telemetry Monitor",
                titleUr = "لائیو سی پی یو، ریم و اسٹوریج ٹیلی میٹری",
                descEn = "Audits CPU cores, free RAM, internal GB storage, battery temp, and network.",
                descUr = "سی پی یو کورز، ریم، اسٹوریج اسپیس، بیٹری حرارت اور نیٹ ورک کی مکمل رپورٹ۔",
                samplePrompt = "show system telemetry monitor",
                category = "System & Sensors",
                color = JarvisEmerald
            ),
            // 85. Specialized Copilot Persona Switcher
            SuperpowerItem(
                id = "copilot_personas",
                icon = Icons.Default.ManageAccounts,
                titleEn = "85. Specialized Copilot Personas",
                titleUr = "ماہر کوپائلٹ موڈز (کوڈر / ٹیوٹر / کوچ)",
                descEn = "Switch JARVIS between Butler, Code Architect, Language Tutor, Study Buddy, & Coach.",
                descUr = "جاروس کو کوڈ آرکیٹیکٹ، لینگویج ٹیوٹر، اسٹڈی بڈی یا فٹنس کوچ موڈ میں بدلیں۔",
                samplePrompt = "switch copilot mode to Code Architect",
                category = "Productivity & AI",
                color = JarvisGold
            ),
            // 86. Spotify & Media Voice Controller
            SuperpowerItem(
                id = "media_controller",
                icon = Icons.Default.LibraryMusic,
                titleEn = "86. Spotify & Media Voice Control",
                titleUr = "اسپاٹیفائی و میڈیا پلے بیک کنٹرولر",
                descEn = "Play, pause, skip next/previous tracks, or launch Spotify completely hands-free.",
                descUr = "موسیقی چلائیں، روکیں، اگلا گانا لگائیں یا اسپاٹیفائی کھولیں۔",
                samplePrompt = "media next track",
                category = "Media & Creative",
                color = Color(0xFF1DB954)
            ),
            // 87. Document & Clipboard Q&A Analyzer
            SuperpowerItem(
                id = "clipboard_doc_qa",
                icon = Icons.Default.Description,
                titleEn = "87. Document & Clipboard Q&A",
                titleUr = "دستاویز و کلپ بورڈ تجزیہ کار",
                descEn = "Analyzes copied articles or notes for word count, embedded links, emails, and gist.",
                descUr = "کاپی شدہ مضامین یا ای میلز سے لنکس، الفاظ اور خلاصہ فوراً نکالے۔",
                samplePrompt = "analyze clipboard document",
                category = "Productivity & AI",
                color = JarvisElectricBlue
            ),
            // 88. Biometric & Lockscreen Security Vault
            SuperpowerItem(
                id = "security_vault",
                icon = Icons.Default.Fingerprint,
                titleEn = "88. Biometric & Security Vault Audit",
                titleUr = "بائیومیٹرک و اسکرین لاک سیکیورٹی آڈٹ",
                descEn = "Verifies hardware lockscreen PIN/biometric encryption to protect personal vault data.",
                descUr = "آپ کے ذاتی ڈیٹا کے تحفظ کے لیے اسکرین لاک اور بائیومیٹرک سیکیورٹی کی جانچ۔",
                samplePrompt = "check security vault status",
                category = "Security & Safety",
                color = JarvisCrimson
            ),
            // 89. Personal Executive Daily Briefing
            SuperpowerItem(
                id = "executive_briefing",
                icon = Icons.Default.DashboardCustomize,
                titleEn = "89. Personal Executive Briefing",
                titleUr = "ذاتی ایگزیکٹو یومیہ بریفنگ",
                descEn = "Fuses saved Personal Memories, Reminders, Notes, Battery, and Schedule aloud.",
                descUr = "محفوظ یادداشتیں، ریمائنڈرز، نوٹس اور بیٹری اسٹیٹس ایک جامع بریفنگ میں۔",
                samplePrompt = "give my personal daily briefing",
                category = "JARVIS System",
                color = JarvisGold
            ),
            // 90. Web Article & Link Title Inspector
            SuperpowerItem(
                id = "web_inspector",
                icon = Icons.Default.Language,
                titleEn = "90. Web Article Link Inspector",
                titleUr = "ویب آرٹیکل و لنک انسپکٹر",
                descEn = "Fetches webpage titles and previews links safely before opening in browser.",
                descUr = "کسی بھی ویب لنک کو کھولنے سے پہلے اس کا عنوان اور محفوظ خلاصہ چیک کریں۔",
                samplePrompt = "inspect webpage https://developer.android.com",
                category = "Research & Intel",
                color = JarvisCyan
            ),
            // 91. Website Defense Live Security Header Audit
            SuperpowerItem(
                id = "website_defense_audit",
                icon = Icons.Default.Shield,
                titleEn = "91. Website Defense Security Audit",
                titleUr = "ویب سائٹ ڈیفنس سیکیورٹی آڈٹ",
                descEn = "Inspects your website's HTTPS, response time, HSTS, CSP & X-Frame headers.",
                descUr = "اپنی ویب سائٹ کا HTTPS، رسپانس ٹائم اور سیکیورٹی ہیڈرز کا لائیو آڈٹ کریں۔",
                samplePrompt = "attack check https://example.com",
                category = "Security & Safety",
                color = JarvisEmerald
            ),
            // 92. Website Emergency Recovery & Hardening
            SuperpowerItem(
                id = "website_recovery_guide",
                icon = Icons.Default.AdminPanelSettings,
                titleEn = "92. Website Recovery & Cloudflare Guide",
                titleUr = "ویب سائٹ ریکوری و سیکیورٹی سیٹ اپ",
                descEn = "Step-by-step recovery for downtime/defacement plus Cloudflare WAF, SSL & 2FA.",
                descUr = "سائٹ ڈاؤن یا ہیک ریکوری اسٹیپس اور Cloudflare WAF، SSL و 2FA سیٹ اپ۔",
                samplePrompt = "secure my website setup",
                category = "Security & Safety",
                color = JarvisCrimson
            ),
            // 93. Master Command Modes (Quick, Detail, Build, Termux)
            SuperpowerItem(
                id = "master_command_mode",
                icon = Icons.Default.Bolt,
                titleEn = "93. Master Prompt Command Modes",
                titleUr = "ماسٹر کمانڈ موڈز (کوئیک / ڈیٹیل / بلڈ)",
                descEn = "Switch JARVIS output engine between Quick ⚡, Detail 📋, Build 🔨, & Termux 🖥️.",
                descUr = "جاروس کو کوئیک، ڈیٹیل، ایپ بلڈ یا ٹرمیکس کمانڈ موڈ میں فوری تبدیل کریں۔",
                samplePrompt = "switch to build mode",
                category = "Productivity & AI",
                color = JarvisGold
            ),
            // 94. Dynamic Master Prompt Rule Injector
            SuperpowerItem(
                id = "master_prompt_rule_add",
                icon = Icons.Default.EditNote,
                titleEn = "94. Expandable Master Prompt Rules",
                titleUr = "کسٹم ماسٹر پرامپٹ رولز انجن",
                descEn = "Inject new priority rules into JARVIS Master Prompt v4.0 persisted in Room DB.",
                descUr = "جاروس کے ماسٹر پرامپٹ میں اپنے نئے قوانین اور ترجیحات شامل کریں۔",
                samplePrompt = "add master rule: Always give Python examples cleanly",
                category = "Productivity & AI",
                color = JarvisPurple
            ),
            // 95. Local Privacy & Log Lockdown Audit
            SuperpowerItem(
                id = "privacy_local_lockdown",
                icon = Icons.Default.VerifiedUser,
                titleEn = "95. Local Privacy Core Audit",
                titleUr = "لوکل پرائیویسی و ڈیٹا آڈٹ",
                descEn = "Audits local-only Room storage, memories & API key isolation on your phone.",
                descUr = "فون پر محفوظ مقامی ڈیٹا، یادداشتوں اور پرائیویسی تحفظ کی مکمل جانچ۔",
                samplePrompt = "check privacy core audit",
                category = "Security & Safety",
                color = JarvisCyan
            )
        )
    }
}
