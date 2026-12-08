package com.example.data.academy

data class AcademyLesson(
    val title: String,
    val durationMinutes: Int,
    val lessonContent: String,
    val practicalDemo: String,
    val exercise: String,
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class AcademyCourse(
    val id: String,
    val number: Int,
    val title: String,
    val badge: String,
    val introduction: String,
    val objectives: List<String>,
    val lessons: List<AcademyLesson>,
    val assignmentTitle: String,
    val assignmentBrief: String,
    val quiz: List<QuizQuestion>,
)

object AcademyCurriculum {
    val courses: List<AcademyCourse> = listOf(
        AcademyCourse(
            id = "event_planning",
            number = 1,
            title = "Professional Event Planning",
            badge = "Core Certification",
            introduction = "Master end-to-end event architecture from client discovery to post-event reconciliation for weddings, corporate conferences, birthdays, and ceremonies across Nigeria.",
            objectives = listOf(
                "Design structured production timelines, Run-of-Show sheets, and vendor SLAs.",
                "Manage guest capacities, seating charts, and VIP hospitality protocols.",
                "Prevent common Nigerian event day bottlenecks (power backup, vendor lateness, gate control)."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Discovery, Briefs & Concept Architecture",
                    durationMinutes = 25,
                    lessonContent = "Every flawless event starts with a diagnostic client discovery call. Capture non-negotiables: date, guest count (plus 15% Nigerian Owambe buffer), venue type, cultural rites, and realistic Naira ceiling.",
                    practicalDemo = "Walk through a 300-guest Ibadan wedding brief: convert vague wishes ('classy and lively') into 5 concrete deliverables: venue layout, catering flow, MC pacing, generator backup, and gate security.",
                    exercise = "Draft a 1-page client discovery questionnaire covering Venue, Power, Catering, Security, and Contingency."
                ),
                AcademyLesson(
                    title = "Production Schedules & Vendor Coordination",
                    durationMinutes = 30,
                    lessonContent = "Build a 12-week countdown paired with an hour-by-hour Event-Day Call Sheet. Stagger vendor load-in: marquee & draping (T-24h), lighting & sound (T-8h), florals (T-5h), catering warmers (T-3h).",
                    practicalDemo = "Simulate a vendor delay at 7:00 AM on wedding morning and trigger a backup plan using call-sheet buffer blocks without delaying the church exit.",
                    exercise = "Create a T-48h to T+2h Run-of-Show timeline for a 250-guest reception."
                ),
                AcademyLesson(
                    title = "On-Site Crisis Control & Post-Event Closeout",
                    durationMinutes = 20,
                    lessonContent = "Establish a Command Post with walkie-talkies, an emergency kit (safety pins, extension cords, gaffer tape, stain remover, paracetamol), and a vendor sign-off sheet before final balance payouts.",
                    practicalDemo = "Execute a smooth change-over between Yoruba Traditional Engagement and White Wedding reception in the same hall within 75 minutes.",
                    exercise = "List 10 items every Lead Event Planner must carry in their emergency day-of kit."
                )
            ),
            assignmentTitle = "Full Production Blueprint",
            assignmentBrief = "Write a complete 1-day Run-of-Show and vendor load-in schedule for a 400-guest event in Ibadan, including power, security, and catering service waves.",
            quiz = listOf(
                QuizQuestion(
                    question = "When budgeting guest count for an open Nigerian wedding reception, what buffer is industry best practice?",
                    options = listOf("Exact count only", "10% to 15% contingency buffer", "Reduce by 20%", "Double the tables"),
                    correctIndex = 1,
                    explanation = "A 10%–15% buffer absorbs unexpected plus-ones without bankrupting catering margins."
                ),
                QuizQuestion(
                    question = "Which vendor should load in FIRST inside an empty banquet hall?",
                    options = listOf("Cake designer", "DJ & Band", "Draping, trussing & rigging team", "Ushers"),
                    correctIndex = 2,
                    explanation = "Overhead rigging, draping, and stage framing must be completed before floor tables, florals, or delicate cakes enter."
                ),
                QuizQuestion(
                    question = "When should vendor final balance payments ideally be tied to?",
                    options = listOf("Verbal promise before load-in", "Verified delivery & pre-agreed milestone sign-off", "One month later", "Only after social media posts"),
                    correctIndex = 1,
                    explanation = "Milestone-based payouts protect both client expectations and vendor accountability."
                )
            )
        ),
        AcademyCourse(
            id = "event_decoration",
            number = 2,
            title = "Event Decoration & Spatial Design",
            badge = "Design Studio",
            introduction = "Learn spatial proportion, colour theory, luxury backdrop engineering, floral styling, and lighting contrast for weddings, birthdays, and traditional stages.",
            objectives = listOf(
                "Pair refined colour palettes (60-30-10 rule) for crisp luxury aesthetics.",
                "Design cohesive entrances, focal stages, and guest table centerpieces.",
                "Price decor installations accurately factoring breakage, transport, and crew hours."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Colour Harmony & Luxury Material Selection",
                    durationMinutes = 25,
                    lessonContent = "Apply the 60-30-10 rule: 60% architectural neutral (ivory, white, champagne), 30% structural tone (espresso, emerald, royal navy), 10% metallic shimmer (brushed gold or crystal).",
                    practicalDemo = "Transform a bright white marquee using ivory spandex, black Chiavari chairs, gold chargers, and warm 2700K pin-spots.",
                    exercise = "Build three 60-30-10 colour boards for a White Wedding, a 50th Birthday, and a Yoruba Engagement."
                ),
                AcademyLesson(
                    title = "Backdrop Engineering, Stages & Floral Balance",
                    durationMinutes = 30,
                    lessonContent = "Calculate sightlines so seated guests can see the couple's stage clearly. Balance tall elevated centerpieces (above eye-level, >= 65cm) with low lush runners (<= 25cm) so table conversation is unobstructed.",
                    practicalDemo = "Measure a 24ft x 12ft stage backdrop using curved acrylic panels, asymmetric white hydrangea clouds, and safe ballast weights.",
                    exercise = "Sketch centerpiece height clearances and calculate stem counts for 20 banquet tables."
                ),
                AcademyLesson(
                    title = "Lighting Mood & Entrance Tunnel Storytelling",
                    durationMinutes = 20,
                    lessonContent = "Decor without lighting looks flat. Pair uplights, warm fairy canopies, and aisle floor decals so guest photos look editorial at both afternoon and evening events.",
                    practicalDemo = "Stage a grand entrance tunnel combining floral pillars, mirror walkway panels, and warm amber wash lights.",
                    exercise = "List 5 lighting fixtures that elevate white-and-gold decor on a moderate budget."
                )
            ),
            assignmentTitle = "Signature Decor Concept Pitch",
            assignmentBrief = "Propose a full decor design for a 300-guest Champagne Gold & Emerald banquet including entrance, stage, table setting, and itemized material list.",
            quiz = listOf(
                QuizQuestion(
                    question = "What is the ideal height rule for low table centerpieces so guests can converse across the table?",
                    options = listOf("45cm–50cm", "25cm or lower", "90cm", "120cm"),
                    correctIndex = 1,
                    explanation = "Centerpieces 25cm or lower stay below seated eye-level, keeping conversation effortless."
                ),
                QuizQuestion(
                    question = "In the 60-30-10 design rule, what role does the 10% accent colour usually play?",
                    options = listOf("Floor carpeting", "Metallic accents, chargers, and focal pops", "Ceiling drapes", "Parking signs"),
                    correctIndex = 1,
                    explanation = "The 10% accent (such as brushed gold or bold floral tones) delivers high visual contrast without overwhelming the room."
                ),
                QuizQuestion(
                    question = "Which lighting temperature creates the warmest, most flattering skin tones for banquet photography?",
                    options = listOf("6500K harsh daylight blue", "2700K–3000K warm tungsten/amber", "Green LED wash", "Flashing strobe"),
                    correctIndex = 1,
                    explanation = "Warm 2700K–3000K lighting complements gold finishes and flatters guest portraits."
                )
            )
        ),
        AcademyCourse(
            id = "catering_culinary",
            number = 3,
            title = "Catering & Culinary Skills",
            badge = "Culinary Mastery",
            introduction = "Master high-volume Nigerian and continental catering: authentic measurement conversions (cups, derica, paint rubber, bags), food safety, portion control, and profit costing.",
            objectives = listOf(
                "Convert guest counts into exact Nigerian market quantities (rice bags, oil kegs, meat kilos).",
                "Standardize party Jollof, Swallow & Egusi/Efo Riro, Small Chops, and Continental buffets.",
                "Price catering quotations with accurate food cost %, fuel, staffing, and net margin."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Nigerian Bulk Measurements & Portion Science",
                    durationMinutes = 30,
                    lessonContent = "1 standard 50kg bag of parboiled long-grain rice yields roughly 220–250 generous Nigerian party portions (or ~280–300 buffet portions when paired with Swallow and Small Chops). 1 paint rubber (4L bucket) holds ~14–16 standard cups (~3.5–4kg).",
                    practicalDemo = "Scale a Party Jollof Rice + Fried Rice + Pepper Chicken menu for 300 guests using bags, 25L vegetable oil kegs, tomato baskets, and chicken cartons.",
                    exercise = "Calculate exact rice bags, oil litres, and protein portions for 500 guests."
                ),
                AcademyLesson(
                    title = "Smoky Party Jollof, Swallows & Hygienic Prep",
                    durationMinutes = 30,
                    lessonContent = "Control base sauce reduction (Tatashe, Ata Rodo, Plum Tomatoes, Onions) before adding washed rice. Maintain strict cold-chain for proteins and use chafing dishes with sterno fuel above 63°C during service.",
                    practicalDemo = "Time a 4-pot commercial firewood/gas burner schedule so rice finishes 45 minutes before service without soggy grains.",
                    exercise = "Write a HACCP-inspired food safety checklist for outdoor catering in Moniya/Ibadan."
                ),
                AcademyLesson(
                    title = "Catering Quotation & Profit Engineering",
                    durationMinutes = 25,
                    lessonContent = "Keep raw ingredient cost between 40%–48% of selling price; allocate 18%–22% for cooking gas, firewood, logistics, and servers; target 28%–35% gross profit.",
                    practicalDemo = "Compare per-plate pricing for Economy (₦5,500/plate), Classic (₦9,500/plate), and Executive Banquet (₦16,000/plate).",
                    exercise = "Price a 200-guest 3-course menu showing ingredient cost, overhead, and profit margin."
                )
            ),
            assignmentTitle = "300-Guest Market List & Costing",
            assignmentBrief = "Prepare a complete Nigerian & Continental market shopping list (in bags, kegs, crates, and Naira) plus per-plate quotation for 300 guests.",
            quiz = listOf(
                QuizQuestion(
                    question = "Approximately how many standard party portions does one 50kg bag of rice yield in Nigerian event catering?",
                    options = listOf("80–100 portions", "220–250 portions", "600–700 portions", "40–50 portions"),
                    correctIndex = 1,
                    explanation = "A 50kg bag reliably feeds about 220–250 generous event plates depending on side dishes."
                ),
                QuizQuestion(
                    question = "What minimum safe hot-holding temperature should buffet chafing dishes maintain?",
                    options = listOf("25°C", "40°C", "63°C or higher", "15°C"),
                    correctIndex = 2,
                    explanation = "Holding hot food at 63°C+ prevents bacterial growth in the temperature danger zone."
                ),
                QuizQuestion(
                    question = "In healthy catering pricing, what target range should raw food ingredients occupy of total quotation?",
                    options = listOf("85%–95%", "40%–48%", "10%–15%", "75%–80%"),
                    correctIndex = 1,
                    explanation = "Keeping ingredients around 40%–48% leaves room for cooking gas, transport, staff wages, and real profit."
                )
            )
        ),
        AcademyCourse(
            id = "professional_ushering",
            number = 4,
            title = "Professional Ushering & Protocol",
            badge = "Hospitality Frontline",
            introduction = "Train elite, poised ushers in VIP reception, seating choreography, table service discipline, crowd control, and luxury event etiquette.",
            objectives = listOf(
                "Calculate usher-to-guest ratios (1 usher per 20–25 guests, plus VIP leads).",
                "Manage access control, gift desks, Aso-Ebi tables, and seating flow gracefully.",
                "Enforce uniform grooming, posture, body language, and crisis de-escalation."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Grooming, Poise & First-Impression Protocol",
                    durationMinutes = 20,
                    lessonContent = "Ushers are the living brand of an event. Standardize posture, warm eye contact, two-handed welcome gestures, discreet earpieces, and zero phone scrolling on duty.",
                    practicalDemo = "Run a 15-minute pre-event grooming & briefing inspection for a 12-person ushering squad.",
                    exercise = "Write a 10-point Ushering Conduct Charter for 3ES Events Palace."
                ),
                AcademyLesson(
                    title = "Gate Control, VIP Escort & Seating Matrix",
                    durationMinutes = 25,
                    lessonContent = "Separate entrance lanes: VIP/Elders, Digital Access/IV Card, and General Guests. Assign 2 dedicated ushers strictly to the Bridal/Celebrant High Table.",
                    practicalDemo = "Simulate seating 400 guests within 35 minutes using numbered table paddles and color-coded wristbands.",
                    exercise = "Map usher zones (Gate, Gift Desk, High Table, Hall Aisles, Exit) for a 14-usher team."
                ),
                AcademyLesson(
                    title = "Souvenir Distribution & Exit Etiquette",
                    durationMinutes = 20,
                    lessonContent = "Prevent souvenir rush by distributing packs per table row or via verified token cards at exit checkpoints while maintaining warm farewells.",
                    practicalDemo = "Organize controlled distribution of 350 branded gift bags without crowding the dance floor.",
                    exercise = "Design a souvenir accountability log for 300 VIP and regular packs."
                )
            ),
            assignmentTitle = "Ushering Duty Roster & Briefing Manual",
            assignmentBrief = "Create a complete staffing ratio, duty rotation schedule, and guest reception SOP for a 10-usher team handling a corporate Gala Dinner.",
            quiz = listOf(
                QuizQuestion(
                    question = "What is the recommended standard usher-to-guest ratio for smooth seated banquet service?",
                    options = listOf("1 usher per 100 guests", "1 usher per 20–25 guests", "1 usher per 3 guests", "1 usher for the whole hall"),
                    correctIndex = 1,
                    explanation = "One usher per 20–25 guests ensures fast seating, water/drink awareness, and calm crowd flow."
                ),
                QuizQuestion(
                    question = "Which practice prevents chaotic souvenir rushes at Nigerian parties?",
                    options = listOf("Throwing packs from the stage", "Token-verified or table-by-table distribution", "Giving everything at the entrance gate", "Hiding souvenirs until midnight"),
                    correctIndex = 1,
                    explanation = "Table-by-table or token-verified exit distribution keeps aisles safe and ensures every invited guest receives theirs."
                )
            )
        ),
        AcademyCourse(
            id = "mixology",
            number = 5,
            title = "Event Mixology & Beverage Craft",
            badge = "Bar & Lounge",
            introduction = "Craft signature mocktails, cocktails, and elevated Nigerian-inspired event drinks (Zobo Infusions, Chapman Royale, Pineapple-Ginger Fizz) with batch scaling.",
            objectives = listOf(
                "Balance sweet, sour, bitter, botanical, and effervescent flavour profiles.",
                "Scale single-glass recipes accurately into 50L and 200-guest batch dispensers.",
                "Design clean mobile bar setups, garnish prep, and non-alcoholic VIP menus."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Flavour Balance & Nigerian Signature Infusions",
                    durationMinutes = 25,
                    lessonContent = "Great mocktails follow the Golden Ratio: 2 parts base juice/tea (Zobo, Pineapple, Watermelon), 1 part citrus (lime/lemon), 0.75 part spiced syrup (ginger, clove, hibiscus), topped with soda or tonic.",
                    practicalDemo = "Build a Hibiscus-Pineapple Zobo Spritz and a Classic Nigerian Chapman with cucumber ribbons and citrus wheels.",
                    exercise = "Create 3 signature non-alcoholic mocktail recipes for a family-friendly naming ceremony."
                ),
                AcademyLesson(
                    title = "Batch Scaling & Ice Management",
                    durationMinutes = 25,
                    lessonContent = "Never add carbonated mixers or ice to bulk dispenser batches until service begins—pre-batch bases only and chill overnight. Budget 0.5kg–0.8kg of crystal ice per guest.",
                    practicalDemo = "Scale a single 250ml mocktail into a 50-litre batch formula with exact bottle counts.",
                    exercise = "Calculate total syrup, juice, soda, and ice quantities for 250 cocktail/mocktail guests."
                )
            ),
            assignmentTitle = "Signature 4-Drink Event Bar Menu",
            assignmentBrief = "Design a 4-drink bar menu (2 Nigerian mocktails, 2 classic cocktails) with batch measurements for 150 guests and estimated cost per glass.",
            quiz = listOf(
                QuizQuestion(
                    question = "When batching sparkling mocktails hours before an event, when should soda or sparkling water be added?",
                    options = listOf("The night before", "Right at service/pouring time", "During fruit boiling", "3 hours prior in warm tanks"),
                    correctIndex = 1,
                    explanation = "Adding carbonated mixers at pouring preserves crisp effervescence and prevents flat drinks."
                ),
                QuizQuestion(
                    question = "How much ice should a mobile event bar typically budget per guest?",
                    options = listOf("50g", "0.5kg to 0.8kg", "5kg", "None needed"),
                    correctIndex = 1,
                    explanation = "0.5kg–0.8kg per guest covers both glass chilling and bar service bins across a 5-hour event."
                )
            )
        ),
        AcademyCourse(
            id = "business_management",
            number = 6,
            title = "Event Business Management",
            badge = "Executive Track",
            introduction = "Build a profitable, structured hospitality enterprise: pricing models, staff payroll, vendor contracts, cashflow reserves, and scalable operations.",
            objectives = listOf(
                "Separate business revenue from personal spending and retain equipment reserves.",
                "Structure milestone deposits (e.g., 60% booking, 30% T-14 days, 10% completion).",
                "Draft clear service agreements that protect against inflation and scope creep."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Pricing, Margins & Inflation Protection",
                    durationMinutes = 25,
                    lessonContent = "Never quote flat prices valid for 12 months without an inflation/market-index clause. Include a 14-day quote validity window and clearly separate management fee from reimbursable vendor pass-throughs.",
                    practicalDemo = "Audit a under-priced decor package and rebuild it with depreciation, transport, crew meals, and 30% net margin.",
                    exercise = "Write a 3-tier service pricing sheet (Silver, Gold, Palace Royal) for your business."
                ),
                AcademyLesson(
                    title = "Contracts, Deposits & Cashflow Discipline",
                    durationMinutes = 25,
                    lessonContent = "Secure non-refundable retainer deposits to lock dates. Hold 10% of every job profit in an Asset Maintenance Fund for chairs, chafing dishes, and linens.",
                    practicalDemo = "Review a Nigerian service contract covering postponement, overtime hours after 8 PM, and damage deposits.",
                    exercise = "List 6 mandatory clauses every event vendor contract must include."
                )
            ),
            assignmentTitle = "90-Day Event Business Growth Plan",
            assignmentBrief = "Outline your service tiers, target monthly revenue in Naira, expense budget, and equipment reinvestment plan for the next 90 days.",
            quiz = listOf(
                QuizQuestion(
                    question = "Why should event quotations include a 7–14 day validity window?",
                    options = listOf("To confuse clients", "To protect against market price fluctuations in food and materials", "To charge extra tax", "It is optional decoration"),
                    correctIndex = 1,
                    explanation = "Ingredient and decor material costs change quickly; validity windows protect your profit margin."
                ),
                QuizQuestion(
                    question = "What is the safest deposit structure before committing vendors and purchasing materials?",
                    options = listOf("0% upfront, pay after the party", "60%–70% mobilization deposit upon signing", "5% deposit", "Barter trade"),
                    correctIndex = 1,
                    explanation = "A 60%–70% mobilization deposit covers upfront vendor locks and inventory without straining business cash."
                )
            )
        ),
        AcademyCourse(
            id = "customer_service",
            number = 7,
            title = "Luxury Customer Service",
            badge = "Client Experience",
            introduction = "Deliver five-star client communication, empathetic complaint resolution, transparent progress updates, and referral-driving post-event care.",
            objectives = listOf(
                "Respond to WhatsApp and phone inquiries within SLA with structured discovery.",
                "Handle anxious brides, demanding corporate leads, and last-minute changes calmly.",
                "Turn completed clients into repeat corporate accounts and word-of-mouth ambassadors."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Consultative Inquiries & Trust Building",
                    durationMinutes = 20,
                    lessonContent = "When a client asks 'How much do you charge?', never reply with a single raw figure. Acknowledge their celebration, ask 3 clarifying questions (Date, Guest Count, Location), and send a curated range.",
                    practicalDemo = "Compare a weak 1-line WhatsApp reply vs. a warm 3ES hospitality response that books a consultation.",
                    exercise = "Write 3 WhatsApp greeting templates for Wedding, Corporate, and Academy inquiries."
                ),
                AcademyLesson(
                    title = "De-escalation & Post-Event Delight",
                    durationMinutes = 20,
                    lessonContent = "Use the L.E.A.R.N. framework (Listen, Empathize, Apologize sincerely, Resolve swiftly, Notify follow-up). Follow up 48 hours after every event with a thank-you note and review link.",
                    practicalDemo = "Roleplay resolving a sudden rain shower or missing VIP chair without raising tension.",
                    exercise = "Draft a 48-hour post-event thank-you message requesting client feedback."
                )
            ),
            assignmentTitle = "Client Service Playbook",
            assignmentBrief = "Create an inquiry-to-post-event communication sequence (5 touchpoints) tailored to Nigerian wedding and corporate clients.",
            quiz = listOf(
                QuizQuestion(
                    question = "When a prospect immediately asks 'What is your price?' on WhatsApp, what is the best first step?",
                    options = listOf("Ignore them", "Warmly congratulate them and ask guest count, date, and location to quote accurately", "Send a random low figure", "Tell them to call back next week"),
                    correctIndex = 1,
                    explanation = "Qualifying date, location, and guest count builds trust and prevents inaccurate under-quoting."
                )
            )
        ),
        AcademyCourse(
            id = "event_marketing",
            number = 8,
            title = "Event Marketing & Digital Growth",
            badge = "Growth & Brand",
            introduction = "Position your hospitality brand for high-ticket bookings across Instagram, WhatsApp Status, Facebook, Google Business Profile, and local Ibadan/Oyo partnerships.",
            objectives = listOf(
                "Craft high-converting event reels, carousels, and WhatsApp broadcast offers.",
                "Capture social proof (behind-the-scenes, setup time-lapses, client testimonials).",
                "Build referral pipelines with halls, photographers, MCs, and Alagas."
            ),
            lessons = listOf(
                AcademyLesson(
                    title = "Visual Storytelling & Content Pillars",
                    durationMinutes = 25,
                    lessonContent = "Rotate 4 content pillars weekly: 1) Before-and-After Transformations, 2) Behind-the-Scenes Craft, 3) Client Praise & Results, 4) Educational Tips & Seasonal Packages.",
                    practicalDemo = "Turn a single Saturday setup in Moniya into 5 social assets: 1 Reel, 1 Carousel, 3 WhatsApp Status slides.",
                    exercise = "Plan a 7-day Instagram + WhatsApp Status calendar for an upcoming holiday season."
                ),
                AcademyLesson(
                    title = "Local Partnerships & High-Ticket Funnels",
                    durationMinutes = 20,
                    lessonContent = "Partner with banquet venues, MCs, photographers, and bakeries to cross-refer preferred packages. Offer a downloadable event checklist to capture leads into WhatsApp Broadcast lists.",
                    practicalDemo = "Structure an early-bird Ember-months wedding & corporate retreat promo without discounting brand prestige.",
                    exercise = "Write a pitch message proposing a referral partnership to a venue manager."
                )
            ),
            assignmentTitle = "14-Day Booking Campaign",
            assignmentBrief = "Design a 14-day multi-channel campaign (Instagram, Facebook, WhatsApp) promoting your flagship event or catering package.",
            quiz = listOf(
                QuizQuestion(
                    question = "Which content format consistently drives the highest local trust for event planners and decorators?",
                    options = listOf("Copied stock internet photos", "Authentic before-and-after setup transformations and real BTS clips", "Empty text-only quotes every day", "Posting once every 3 months"),
                    correctIndex = 1,
                    explanation = "Real transformations and behind-the-scenes proof assure clients you can actually execute at scale."
                )
            )
        )
    )
}
