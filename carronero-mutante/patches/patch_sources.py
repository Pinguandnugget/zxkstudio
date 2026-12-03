#!/usr/bin/env python3
"""Apply small Yarn/GeckoLib 1.21.1 compatibility fixes to the packed source."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
entity = ROOT / "src/main/java/com/zxkstudio/carronero/CarroneroEntity.java"
commands = ROOT / "src/main/java/com/zxkstudio/carronero/CarroneroCommands.java"

s = entity.read_text(encoding="utf-8")
if "import net.minecraft.entity.LivingEntity;" not in s:
    s = s.replace("import net.minecraft.entity.EntityType;\n",
                  "import net.minecraft.entity.EntityType;\nimport net.minecraft.entity.LivingEntity;\n", 1)

s = s.replace(
    """player -> player.isAlive() && !player.isCreative() && !player.isSpectator()
                        && (player.getHealth() <= player.getMaxHealth() * 0.40f
                        || CarroneroSpawnManager.isInCombat(player))))""",
    """player -> player instanceof PlayerEntity target && target.isAlive()
                        && !target.isCreative() && !target.isSpectator()
                        && (target.getHealth() <= target.getMaxHealth() * 0.40f
                        || CarroneroSpawnManager.isInCombat(target))))"""
)
s = s.replace("protected boolean tryAttack(Entity target)", "public boolean tryAttack(Entity target)")
s = s.replace(
    """controllers.add(new AnimationController<>(this, "main", 3, this::animationPredicate)
                .setTransitionTicks(4));""",
    """controllers.add(new AnimationController<>(this, "main", 3, this::animationPredicate));"""
)
entity.write_text(s, encoding="utf-8")

s = commands.read_text(encoding="utf-8")
s = s.replace(
    "source.getBlockPos()",
    "BlockPos.ofFloored(source.getPosition().x, source.getPosition().y, source.getPosition().z)"
)
commands.write_text(s, encoding="utf-8")

# Gradle's sourcesJar also sees the generated resource directory.
build_gradle = ROOT / "build.gradle"
g = build_gradle.read_text(encoding="utf-8")
dependency = "\ntasks.named('sourcesJar') {\n    dependsOn tasks.named('generateCarroneroSounds')\n}\n"
if "tasks.named('sourcesJar')" not in g:
    g += dependency
build_gradle.write_text(g, encoding="utf-8")

# Fail fast if a future archive revision changes the expected patch points.
checks = [
    "import net.minecraft.entity.LivingEntity;" in entity.read_text(encoding="utf-8"),
    "player instanceof PlayerEntity target" in entity.read_text(encoding="utf-8"),
    "public boolean tryAttack(Entity target)" in entity.read_text(encoding="utf-8"),
    ".setTransitionTicks(4)" not in entity.read_text(encoding="utf-8"),
    "BlockPos.ofFloored(source.getPosition().x" in commands.read_text(encoding="utf-8"),
]
if not all(checks):
    raise SystemExit("Carroñero compatibility patch did not apply cleanly.")
print("Carroñero source compatibility patches applied.")
