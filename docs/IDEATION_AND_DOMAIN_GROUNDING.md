# Ideation & Domain Grounding

## 1. Natural Ideation Strategy

### The Creative Flow
The idea behind **quantum-shield-crypto-starter** did not arrive through a brainstorming session or a forced "what should I build next?" exercise. It arrived the way most genuinely useful ideas arrive — as friction. While working on enterprise Spring Boot services that handled sensitive fields (banking identifiers, national ID numbers, customer reference codes), the same pattern kept repeating: a single static encryption key configured in `application.yml`, rotated rarely, shared widely, and treated as a "set it and forget it" secret. Every time a teammate asked, "what if this key leaks?", the honest answer was: *everything ever written with it is now plaintext to the attacker*.

That recurring discomfort is exactly the kind of signal *Wired to Create* describes — the creative mind is not productive under rigid, manufactured constraints, but it is highly productive when it pays attention to the small, daily annoyances that more disciplined thinkers learn to ignore. The static-key problem was the annoyance. The annotation-driven, per-transaction ephemeral key rotation was the response.

### The Capture System
Ideas like this don't survive without a friction-free place to land. The workflow that kept this concept alive:

- A single plain-text inbox file (and occasionally a paper notebook) where any half-formed idea gets written down within seconds of noticing it — no judgment, no filtering, no "is this good enough?" gate.
- Periodic re-reading of that inbox so ideas can **marinate**. The `@EphemeralSecure` annotation concept, the zero-knowledge negotiation idea, and the per-transaction-stream key model were three separate notes captured weeks apart that only later fused into a single coherent project.
- Deliberate avoidance of premature evaluation. The first time the idea was written down it read like a half-sentence: *"what if the key changed every write?"* That was enough. The capture system's job is to preserve, not to assess.

The lesson: the creative payoff comes from *capturing without filtering*, then revisiting later when the subconscious has had time to connect dots.

---

## 2. The Domain Expertise Rule

### Build What You Understand
A solo developer's strongest unfair advantage is **deep domain context**, and this project sits squarely inside a domain the author already lives in: Java / Spring Boot backend engineering for systems that handle regulated, high-sensitivity data. Years of writing JPA entities, wiring `@ConfigurationProperties`, debugging autoconfiguration ordering, and arguing with security reviewers about Jasypt setups is not background knowledge here — it *is* the problem space. Designing an annotation-driven, autoconfigured starter for that exact audience means every design decision (where the annotation lives, how the `AttributeConverter` plugs in, how the KMS adapter is swappable, how Actuator surfaces health) can be made from lived experience rather than guesswork.

### Eliminate Guesswork
Because the author is the target user, the usual cycle of *imagine a persona → run interviews → run surveys → revise* collapses into something much faster:

- **No persona invention required.** The ideal user is a backend engineer who has felt the pain of static-key encryption in production. The author has been that engineer.
- **No market research detour.** The competing tools (Jasypt, raw JCE, hand-rolled `@Convert(converter = ...)` classes, Vault Transit calls scattered across services) are tools the author has personally hit the limits of.
- **Faster product decisions.** Questions like "should the annotation be field-level or class-level?" or "should the KMS client be reactive?" can be decided in minutes by the author asking themselves what they would have wanted last time they hit this problem in a real codebase — instead of waiting on user research cycles.
- **A reliable taste test.** Anything that feels annoying to *use* — verbose config, leaky abstractions, surprising defaults — will be caught immediately because the author will be the first person to integrate it into a real service.

The result is a tight, opinionated library written by someone who already knows what "good" feels like in this domain, which is exactly the advantage a solo developer is supposed to play to.
