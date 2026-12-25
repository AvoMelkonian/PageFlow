// EXPECT: SEM-V
func one(int value): int {
  return value;
}
func bad(): int {
  return one("wrong");
}
