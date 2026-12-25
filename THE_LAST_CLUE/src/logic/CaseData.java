package logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.*;

/**
 * The authored cases. On the first run with MySQL they are copied into the database (see data/DatabaseSetup);
 * after that the game reads them back from MySQL. In file mode they are used straight from here.
 */
public final class CaseData {
    private CaseData() { }

    private static final String Q1 = "Where were you when it happened?";
    private static final String Q2 = "What was your connection to the missing item?";
    private static final String Q3 = "Can you explain the evidence found at the scene?";

    private static Suspect suspect(String name, String alibi, String a1, String a2, String a3) {
        Suspect s = new Suspect(name, alibi);
        s.ask(Q1, a1);
        s.ask(Q2, a2);
        s.ask(Q3, a3);
        return s;
    }

    private static Witness witness(String name, String role, String... questionAndAnswer) {
        Witness w = new Witness(name, role);
        for (int i = 0; i + 1 < questionAndAnswer.length; i += 2) w.ask(questionAndAnswer[i], questionAndAnswer[i + 1]);
        return w;
    }

    private static Evidence phys(String title, String finding) { return new PhysicalEvidence(title, finding); }
    private static Evidence dig(String title, String finding) { return new DigitalEvidence(title, finding); }

    public static List<Case> all() {
        List<Case> cases = new ArrayList<>();
        cases.add(necklace());
        cases.add(server());
        cases.add(exhibition());
        cases.add(platform());
        cases.add(manuscript());
        return cases;
    }

    private static Case necklace() {
        return new Case(1, "The Missing Necklace",
            "A necklace vanished from the locked study of Rao Mansion between 9 and 10 pm.",
            Difficulty.EASY,
            Arrays.asList(
                suspect("Meera (niece)", "On the terrace, on a phone call.",
                    "On the terrace, on the phone with my college friend.",
                    "The necklace was my aunt's. I only admired it.",
                    "My phone record will show I was on the line from nine to a quarter to ten."),
                suspect("Arjun (chef)", "Cooking in the kitchen all evening.",
                    "In the kitchen. I only left to serve dinner at nine.",
                    "I have never even been inside the study.",
                    "Flour on the kitchen door? That is my whole evening."),
                suspect("Vikram (secretary)", "Says he left the house at 8:30.",
                    "I left at 8:30 sharp and drove straight home.",
                    "I manage Mr. Rao's study and its key. That is all.",
                    "Registers and logs can be wrong. I was long gone.")),
            Arrays.asList(witness("Kishore", "Driver",
                "What did you see?", "Vikram's car was still in the driveway when I locked the gate at 9:30.",
                "Did anyone else leave?", "No one. Arjun was in the kitchen window all evening.")),
            Arrays.asList(
                phys("Study door lock", "No forced entry. A key was used."),
                dig("Gate camera log", "Vikram's car left at 9:48 pm, not 8:30."),
                phys("Key cabinet register", "The study key was signed out at 8:52 pm by 'V.' and returned at 9:40 pm."),
                dig("Phone call record", "Meera's phone shows one continuous call from 9:00 to 9:45 pm."),
                phys("Flour on the kitchen door", "Fresh flour prints match a busy evening in the kitchen. Nothing links them to the study.")),
            "Vikram (secretary)");
    }

    private static Case server() {
        return new Case(2, "The Silent Server",
            "Customer data was copied from the company server at night. Someone was inside the office.",
            Difficulty.MEDIUM,
            Arrays.asList(
                suspect("Isha (HR manager)", "In a hiring meeting until midnight.",
                    "In Meeting Room 2 with two candidates until midnight.",
                    "I have no access to the server room at all.",
                    "The meeting minutes will confirm it. Both candidates signed them."),
                suspect("Dev (sysadmin)", "At home, on call by phone.",
                    "At home, on call. Check my VPN log.",
                    "I run the servers, so I know how easy they are to misuse.",
                    "I did not log in that night. The VPN log will show it."),
                suspect("Nikhil (intern)", "Says he left the office at 6 pm.",
                    "I left at 6 pm and took the bus.",
                    "I only have training access to Room 4, in the daytime.",
                    "Badge logs can glitch. Anyone could have used my card.")),
            Arrays.asList(witness("Ramesh", "Night guard",
                "Who did you see after 10 pm?", "A young man in a grey hoodie hurrying to the stairs.",
                "Was anyone else here?", "Ms. Isha's meeting room had its lights on until midnight.")),
            Arrays.asList(
                dig("Server access log", "Database exported at 11:42 pm from the Room 4 terminal."),
                dig("Badge scanner log", "Nikhil's badge opened Room 4 at 11:36 pm."),
                phys("Coffee cup in Room 4", "Belongs to the cleaner. Unrelated."),
                dig("VPN log", "Dev's VPN shows no remote login that night. His laptop stayed offline."),
                phys("Interview minutes", "Hiring minutes signed by two candidates at 12:05 am cover Isha's whole evening.")),
            "Nikhil (intern)");
    }

    private static Case exhibition() {
        return new Case(3, "The Last Exhibition",
            "On opening night, a valuable miniature painting vanished from a locked display room between 8:40 and 9:10 pm.",
            Difficulty.MEDIUM,
            Arrays.asList(
                suspect("Mira Sen", "Giving the opening speech on stage from 8:30 to 9:15 pm.",
                    "On stage with a hundred guests watching me.",
                    "I curated the painting. Losing it ruins me.",
                    "A torn label? Visitors drop them everywhere. And I do not wear a uniform."),
                suspect("Dev Malhotra", "Says he was patrolling the main hall all evening.",
                    "Patrolling the main hall. Ask the guards.",
                    "I only protect the exhibits. I never touch them.",
                    "Logs can be wrong. Plenty of people could ask for an override."),
                suspect("Arjun Rao", "Left the gallery at 8:30 pm after meeting the owner.",
                    "I left at 8:30. The front desk stamped my badge.",
                    "I wanted to buy it, not steal it. The owner said no.",
                    "That is my visitor label. It tore off earlier in the evening.")),
            Arrays.asList(witness("Priya", "Caterer",
                "What did you see after closing?", "Someone in a grey uniform jacket carrying a flat portfolio towards the staff exit.")),
            Arrays.asList(
                dig("Display-case access log", "The case was opened at 8:47 pm with an authorised override. Only the security supervisor's code can issue one."),
                phys("Torn exhibition label", "A visitor label stamped 7:55 pm was found in the service corridor. The dealer's badge shows he left at 8:30 pm."),
                dig("Corridor camera log", "The service corridor camera has a gap from 8:44 to 8:52 pm. Only the security desk can pause recording."),
                phys("Delivery register", "An entry for 'flat portfolio, outbound' was altered from 9:30 to 8:30 pm, in the blue pen used at the security desk."),
                phys("Uniform fibre", "A dark-grey fibre on the display latch matches the security uniform jacket. The curator wore evening dress and visitors wear no uniform."),
                phys("Caterer's statement", "A caterer saw a person in a grey uniform jacket carrying a flat portfolio towards the staff exit after closing.")),
            "Dev Malhotra");
    }

    private static Case platform() {
        return new Case(4, "Midnight at Platform 6",
            "A sealed envelope holding a prototype design vanished from a railway-station cafe storage room between 8:05 and 8:15 pm.",
            Difficulty.MEDIUM,
            Arrays.asList(
                suspect("Nisha Kapoor", "Serving customers at the counter until closing at 8:30.",
                    "At the counter. Half the platform heard me calling orders.",
                    "It was stored in my cafe, so I am responsible for it.",
                    "I never touched the key register. Volunteers manage the keys."),
                suspect("Kabir Shah", "Says he was guiding guests between the hall and the platform.",
                    "Guiding guests. I was everywhere.",
                    "I only handle passes and keys for the organisers.",
                    "Passes get scanned twice all the time. The scanner is faulty."),
                suspect("Rohan Iyer", "Says he was buying a drink at the platform kiosk.",
                    "At the kiosk. I still have the receipt.",
                    "It is partly my design. I am angry, not a thief.",
                    "A note? I write in lowercase. Check my handwriting.")),
            Arrays.asList(witness("Anil", "Platform announcer",
                "Who was at the cafe counter at 8:09?", "Ms. Nisha was serving customers. I could hear her behind my microphone.")),
            Arrays.asList(
                dig("Guest pass scans", "Pass #214 was scanned at the hall door at 7:58 pm and again at the platform gate at 8:03 pm. Passes are printed at the volunteer desk."),
                phys("Kiosk receipt", "A receipt shows Rohan Iyer paying at the platform kiosk at 8:10 pm, in the middle of the theft window."),
                phys("Note under a table", "A note in block capitals reads: 'KEY AT DESK. HAND OVER AFTER THE ANNOUNCEMENT.'"),
                phys("Storage key register", "The storage key was signed out by 'K. Shah' at 7:50 pm and never returned."),
                dig("Announcement recording", "The 8:09 pm announcement recording captures Nisha Kapoor's voice at the cafe counter, in front of customers.")),
            "Kabir Shah");
    }

    private static Case manuscript() {
        return new Case(5, "The Missing Manuscript",
            "An unpublished manuscript disappeared from the university archive shortly before a literary event on Friday evening.",
            Difficulty.HARD,
            Arrays.asList(
                suspect("Leela Menon", "In the main office with the visiting author.",
                    "In my office with the author from half past six.",
                    "I catalogued MS-114. If it is missing, my career suffers.",
                    "The unsigned line worries me. I never leave a checkout unsigned."),
                suspect("Sameer Das", "Says he left the archive at 6:30 pm.",
                    "I left at 6:30 sharp and went home.",
                    "I asked to see it often. That is research, not a crime.",
                    "Many scholars use that printer. Anyone can log in."),
                suspect("Tara Joseph", "Rehearsing at the event venue from 6:15 pm.",
                    "At the venue with the sound crew, from quarter past six.",
                    "I wanted it for the display, but the archivist controls access.",
                    "That is my schedule. I planned to collect it at eight, not earlier.")),
            Arrays.asList(witness("Gopal", "Porter",
                "Who was in the main office?", "Ms. Leela, with the author, from half past six to a quarter past seven.",
                "Who left late?", "A scholar with a bulky bag at five past seven.")),
            Arrays.asList(
                phys("Checkout sheet", "The line for manuscript MS-114 has no signature. Every other checkout on the sheet is signed."),
                phys("Draft event schedule", "Tara Joseph's schedule is annotated 'rehearsal at venue from 6:15 pm; archive pickup 8 pm'. The manuscript was already missing at 7:30."),
                phys("Moved storage box", "Dust marks show a box beside the cabinet was dragged towards the reading desks, where scholars sit."),
                dig("Printer log", "The reader-room printer produced an unscheduled 212-page copy at 6:52 pm under the account 'sdas'."),
                phys("Porter's statement", "The porter saw Leela Menon in the main office with the author from 6:30 to 7:15 pm, and saw a scholar leave at 7:05 pm with a bulky bag.")),
            "Sameer Das");
    }
}
