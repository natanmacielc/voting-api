docker compose up -d
mvn -Dperf.vus=32 -Dperf.durationSec=60 -Dperf.payload=256 -Dtest=VotingPerformanceIT test
