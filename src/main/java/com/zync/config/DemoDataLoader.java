package com.zync.config;

import com.zync.model.*;
import com.zync.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Order(1)
@RequiredArgsConstructor
public class DemoDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final EventRepository eventRepository;
    private final HackathonRequestRepository hackathonRequestRepository;
    private final CommentRepository commentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmail("arjun@college.edu")) return;

        // ── Users ──────────────────────────────────────────────────
        User arjun = userRepository.save(User.builder()
                .name("Arjun Sharma")
                .email("arjun@college.edu")
                .password(passwordEncoder.encode("Demo@1234"))
                .branch("CSE").year(3)
                .bio("Full-stack dev | Open source contributor | Building cool stuff")
                .lookingFor("Hackathon partner, Internship referrals")
                .reputation(420)
                .skills(List.of("Java", "Spring Boot", "React", "PostgreSQL", "Docker"))
                .build());

        User priya = userRepository.save(User.builder()
                .name("Priya Nair")
                .email("priya@college.edu")
                .password(passwordEncoder.encode("Demo@1234"))
                .branch("CSE").year(2)
                .bio("ML enthusiast | Kaggle competitor | Data is beautiful")
                .lookingFor("Research collaborators, ML projects")
                .reputation(310)
                .skills(List.of("Python", "TensorFlow", "PyTorch", "Pandas", "SQL"))
                .build());

        User rahul = userRepository.save(User.builder()
                .name("Rahul Mehta")
                .email("rahul@college.edu")
                .password(passwordEncoder.encode("Demo@1234"))
                .branch("ECE").year(4)
                .bio("Embedded systems + IoT | Final year | Looking for job")
                .lookingFor("Job opportunities, FYP team")
                .reputation(280)
                .skills(List.of("C", "C++", "Arduino", "FPGA", "PCB Design"))
                .build());

        User sneha = userRepository.save(User.builder()
                .name("Sneha Patel")
                .email("sneha@college.edu")
                .password(passwordEncoder.encode("Demo@1234"))
                .branch("IT").year(3)
                .bio("UI/UX designer turned developer | Figma lover")
                .lookingFor("Design collab, Startup team")
                .reputation(195)
                .skills(List.of("Figma", "Flutter", "Dart", "JavaScript", "CSS"))
                .build());

        User vikram = userRepository.save(User.builder()
                .name("Vikram Singh")
                .email("vikram@college.edu")
                .password(passwordEncoder.encode("Demo@1234"))
                .branch("CSE").year(1)
                .bio("Fresher | CP addict | Codeforces Expert")
                .lookingFor("Mentorship, CP practice partner")
                .reputation(145)
                .skills(List.of("C++", "Algorithms", "DSA", "Python"))
                .build());

        User ananya = userRepository.save(User.builder()
                .name("Ananya Krishnan")
                .email("ananya@college.edu")
                .password(passwordEncoder.encode("Demo@1234"))
                .branch("AIDS").year(2)
                .bio("GenAI explorer | Building AI-first products | LLM tinkerer")
                .lookingFor("Co-founder, AI/ML hackathon team")
                .reputation(375)
                .skills(List.of("Python", "LangChain", "OpenAI", "FastAPI", "Next.js"))
                .build());

        // ── Posts ──────────────────────────────────────────────────
        Post p1 = postRepository.save(Post.builder()
                .user(arjun)
                .content("Just deployed my first Spring Boot + React full-stack app on Render 🎉\n\nIt's a campus event management system — students can RSVP to events, clubs can post updates, and there's a live notification feed.\n\nStack: Spring Boot 3 · PostgreSQL · React · Tailwind · WebSockets\n\nGitHub link in bio. Stars appreciated! ⭐")
                .postType("PROJECT").likes(34)
                .build());

        Post p2 = postRepository.save(Post.builder()
                .user(priya)
                .content("Secured 🥈 Silver Medal at Kaggle's Tabular Playground Series!\n\nKey takeaways:\n→ Feature engineering > model complexity\n→ Optuna for hyperparameter tuning saved me hours\n→ Ensemble of XGBoost + LightGBM + CatBoost = unbeatable baseline\n\nShoutout to my teammate @rahul for the late-night debugging sessions 🙏")
                .postType("ACHIEVEMENT").likes(61)
                .build());

        Post p3 = postRepository.save(Post.builder()
                .user(rahul)
                .content("Our IoT Smart Irrigation System won Best Hardware Hack at TechFest 2024! 🏆\n\nWe built a soil moisture sensor network using ESP32 + MQTT + a React dashboard that auto-controls water pumps.\n\nTotal hardware cost: ₹1,800. Impact: 40% water saving in test trials.\n\nProud of what we built in 36 hours!")
                .postType("ACHIEVEMENT").likes(89)
                .build());

        Post p4 = postRepository.save(Post.builder()
                .user(sneha)
                .content("Hot take: Most college project UIs look terrible not because devs can't code, but because nobody taught us design fundamentals.\n\nI'm putting together a 3-session crash course:\n📐 Session 1 – Layout & spacing (Figma)\n🎨 Session 2 – Color theory & typography\n⚡ Session 3 – Component design systems\n\nDM me if interested. Free, virtual, this weekend.")
                .postType("GENERAL").likes(47)
                .build());

        Post p5 = postRepository.save(Post.builder()
                .user(vikram)
                .content("For freshers who want to get into competitive programming:\n\n📌 Week 1-2: Arrays, strings, basic math\n📌 Week 3-4: Recursion + backtracking\n📌 Week 5-6: Binary search patterns\n📌 Week 7-8: Two pointers + sliding window\n\nDo 2 Codeforces problems/day at your current rating. That's it. Consistency beats intensity.\n\nFeel free to DM for resources 🙂")
                .postType("RESOURCE").likes(103)
                .build());

        Post p6 = postRepository.save(Post.builder()
                .user(ananya)
                .content("I built a RAG-based study assistant using LangChain + Mistral-7B that answers questions from your own PDF notes.\n\nResults: Answers 87% of exam questions correctly from handwritten scanned notes 🤯\n\nTech: LangChain · FAISS vector DB · Mistral-7B-Instruct · Streamlit UI\n\nCode on GitHub — link in comments! Who wants a demo?")
                .postType("PROJECT").likes(78)
                .build());

        Post p7 = postRepository.save(Post.builder()
                .user(arjun)
                .content("Internship secured at Razorpay as SDE Intern for Summer 2024! 🚀\n\nHonestly didn't expect it — applied on a whim after a senior shared the referral link here on Zync.\n\nThis platform works. Tag someone who deserves an internship referral. Let's help each other grow 💙")
                .postType("ACHIEVEMENT").likes(156)
                .build());

        Post p8 = postRepository.save(Post.builder()
                .user(priya)
                .content("Question for ML folks: What's your go-to approach for handling severe class imbalance (1:200 ratio) in a binary classification task?\n\nI've tried:\n✓ SMOTE oversampling\n✓ Class weights in loss function\n✓ Threshold tuning\n\nPrecision-recall tradeoff is killing me. Any tips?")
                .postType("QUESTION").likes(29)
                .build());

        Post p9 = postRepository.save(Post.builder()
                .user(sneha)
                .content("Sharing my Figma component library for college project UIs — it's free!\n\nIncludes:\n• 40+ reusable components\n• Dark + light mode\n• Mobile-first responsive grid\n• Pre-built forms, cards, navbars\n\nFigma Community link below 👇 \nIf it saves you time, drop a 🙏 in comments!")
                .postType("RESOURCE").likes(92)
                .build());

        Post p10 = postRepository.save(Post.builder()
                .user(vikram)
                .content("Placed 47th globally in Codeforces Round 918 (Div 1+2) 🔥\n\nSolved A, B, C, D in 90 mins. Died on E (as expected lol).\n\nRating: 1842 → 1911. Slowly creeping towards Grandmaster. One day 🫡")
                .postType("ACHIEVEMENT").likes(67)
                .build());

        Post p11 = postRepository.save(Post.builder()
                .user(ananya)
                .content("OpenAI just dropped GPT-4o and honestly it changes the game for student projects.\n\nWhat I'm building with it:\n→ Voice-first study companion (no more typing notes)\n→ Auto-grader for peer assignments\n→ Research paper summarizer for our library portal\n\nWho wants to collaborate? Drop your skills below 👇")
                .postType("GENERAL").likes(44)
                .build());

        Post p12 = postRepository.save(Post.builder()
                .user(rahul)
                .content("Final year thesis submitted ✅\n\nTitle: 'Adaptive Load Balancing in Edge Computing Networks using Reinforcement Learning'\n\n18 months of work, 3 paper rejections, 2 rewrites, countless sleepless nights.\n\nTo everyone in final year: It gets better. Push through.\n\n#FinalYear #Research #ECE")
                .postType("ACHIEVEMENT").likes(201)
                .build());

        // ── Comments ───────────────────────────────────────────────
        commentRepository.save(Comment.builder()
                .post(p1).user(priya)
                .content("This is amazing! The WebSocket notification feed is so smooth. Open sourcing it?")
                .build());
        commentRepository.save(Comment.builder()
                .post(p1).user(sneha)
                .content("Love the UI! Did you design it yourself or use a template?")
                .build());
        commentRepository.save(Comment.builder()
                .post(p3).user(arjun)
                .content("Bro this is insane for ₹1800 🔥 What sensors did you use?")
                .build());
        commentRepository.save(Comment.builder()
                .post(p5).user(ananya)
                .content("Saving this. Exactly the roadmap I needed to share with my juniors ❤️")
                .build());
        commentRepository.save(Comment.builder()
                .post(p7).user(priya)
                .content("Congrats!! Well deserved. You've been grinding for this 🎉")
                .build());
        commentRepository.save(Comment.builder()
                .post(p8).user(arjun)
                .content("For extreme imbalance I usually do focal loss + stratified k-fold. Works better than SMOTE for me.")
                .build());
        commentRepository.save(Comment.builder()
                .post(p8).user(ananya)
                .content("Have you tried ensemble with isolation forest for anomaly detection framing? Sometimes reformulating helps.")
                .build());
        commentRepository.save(Comment.builder()
                .post(p12).user(priya)
                .content("This made me tear up a little. Congratulations Rahul!! 🥹")
                .build());
        commentRepository.save(Comment.builder()
                .post(p12).user(sneha)
                .content("Three rejections to a submitted thesis — that's real perseverance. Legend 🙌")
                .build());

        // ── Events ─────────────────────────────────────────────────
        eventRepository.save(Event.builder()
                .creator(arjun)
                .title("Full Stack Dev Workshop — Spring Boot + React")
                .description("Hands-on 4-hour workshop covering REST API design with Spring Boot 3, JWT auth, and connecting to a React frontend. You'll leave with a working project.\n\nBring your laptop. Prerequisites: Basic Java and JavaScript knowledge.")
                .eventType("WORKSHOP")
                .location("CS Lab 3, Block A")
                .eventDate(LocalDateTime.now().plusDays(7))
                .rsvpCount(38)
                .build());

        eventRepository.save(Event.builder()
                .creator(ananya)
                .title("HackNight 2024 — 24hr AI Hackathon")
                .description("Build something incredible with AI in 24 hours! Cash prizes worth ₹50,000.\n\nThemes: EdTech · HealthTech · FinTech · Open Innovation\n\nTeams of 2-4. Mentors from Google, Microsoft and startups will be present.\n\nFood, caffeine, and vibes provided ☕")
                .eventType("HACKATHON")
                .location("Main Auditorium + Innovation Hub")
                .eventDate(LocalDateTime.now().plusDays(14))
                .rsvpCount(124)
                .build());

        eventRepository.save(Event.builder()
                .creator(priya)
                .title("ML Study Circle — Weekly Session #8")
                .description("This week: Transformer architecture deep dive + attention mechanisms visualized.\n\nWe go through 1 paper + 1 implementation every week. Beginner friendly but we don't shy away from math.\n\nPaper of the week: 'Attention Is All You Need' (Vaswani et al.)")
                .eventType("SEMINAR")
                .location("Library Discussion Room 2")
                .eventDate(LocalDateTime.now().plusDays(3))
                .rsvpCount(22)
                .build());

        eventRepository.save(Event.builder()
                .creator(rahul)
                .title("IoT & Embedded Systems Expo")
                .description("Showcase your hardware projects! Open to all students.\n\nWe'll have live demos from final year students, a PCB soldering workshop, and a talk by industry engineers from Texas Instruments.\n\nBest project wins ₹5,000 + internship fast-track at Bosch.")
                .eventType("EXPO")
                .location("Electronics Lab Complex")
                .eventDate(LocalDateTime.now().plusDays(21))
                .rsvpCount(67)
                .build());

        eventRepository.save(Event.builder()
                .creator(sneha)
                .title("UI/UX Design Sprint — Campus App Redesign")
                .description("Let's redesign our college's official app (yes, the ugly one 😅).\n\nThis is a 6-hour design sprint. You'll work in teams to research, prototype, and present a better student experience.\n\nBrought to you by the Design Club. Figma accounts required.")
                .eventType("WORKSHOP")
                .location("Smart Classroom 101")
                .eventDate(LocalDateTime.now().plusDays(10))
                .rsvpCount(31)
                .build());

        // ── Hackathon Requests ─────────────────────────────────────
        hackathonRequestRepository.save(HackathonRequest.builder()
                .owner(arjun)
                .title("Looking for ML + DevOps teammate for Smart India Hackathon")
                .description("I'm building a real-time crop disease detection system using computer vision. Need someone who knows ML (preferably CNNs) and someone comfortable with cloud deployment.\n\nI'll handle the backend API and mobile integration. Problem statement: Agriculture Smart Solutions.")
                .hackathonName("Smart India Hackathon 2024")
                .requiredSkills("Python, TensorFlow/PyTorch, AWS/GCP, Docker")
                .duration("36 hours + 2 weeks prep")
                .slotsAvailable(2)
                .status("OPEN")
                .build());

        hackathonRequestRepository.save(HackathonRequest.builder()
                .owner(ananya)
                .title("Co-founder wanted — GenAI EdTech startup idea for HackBout")
                .description("I have a working prototype of an AI tutor that adapts to individual learning styles using LLMs. Looking for a strong frontend developer (React/Flutter) and someone with education domain knowledge.\n\nThis could go beyond the hackathon — serious enquiries only please.")
                .hackathonName("HackBout Season 5")
                .requiredSkills("React or Flutter, UI/UX, API integration, GenAI basics")
                .duration("48 hours")
                .slotsAvailable(2)
                .status("OPEN")
                .build());

        hackathonRequestRepository.save(HackathonRequest.builder()
                .owner(priya)
                .title("Data Science team for Flipkart Grid 6.0")
                .description("Flipkart Grid 6.0 is open for registration. I'm strong in ML modelling and data analysis. Need a backend developer and a full-stack person for the dashboard.\n\nPrevious hackathon experience preferred. Let's aim for the finals!")
                .hackathonName("Flipkart Grid 6.0")
                .requiredSkills("Python, SQL, FastAPI or Django, React")
                .duration("Online + offline finals")
                .slotsAvailable(2)
                .status("OPEN")
                .build());

        hackathonRequestRepository.save(HackathonRequest.builder()
                .owner(rahul)
                .title("Hardware hacker needed — HackFest IoT track")
                .description("I'm doing the IoT challenge at HackFest. Need someone who can handle the cloud backend (MQTT broker, REST API) while I focus on hardware/firmware.\n\nWe won last year's hardware track — this time we're going for overall best project.")
                .hackathonName("HackFest 2024")
                .requiredSkills("Node.js or Python, MQTT, AWS IoT or Firebase, REST APIs")
                .duration("36 hours")
                .slotsAvailable(1)
                .status("OPEN")
                .build());

        hackathonRequestRepository.save(HackathonRequest.builder()
                .owner(sneha)
                .title("Designer + developer for Inter-College App Design challenge")
                .description("I'm participating in the IIT Bombay Techfest app design challenge. Looking for a developer to turn my Figma prototype into a working Flutter app.\n\nI'll handle all design, branding, and presentation. You just need to code it. Clean split of work.")
                .hackathonName("Techfest IIT Bombay — AppDesign")
                .requiredSkills("Flutter, Dart, Firebase")
                .duration("2 weeks (online)")
                .slotsAvailable(1)
                .status("OPEN")
                .build());

        System.out.println("✅ Zync demo data loaded — 6 users, 12 posts, 5 events, 5 hackathons");
    }
}
