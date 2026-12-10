# Builds the Romanian recording script (hupi-voce-ro.html) and spreadsheet (hupi-voce-ro.csv)
# from the voice catalogue. Usage, from the repo root:
#   perl tools/voice/recording/script.pl tools/voice/catalog-ro.tsv tools/voice/slow.txt tools/voice/recording
use strict; use warnings; use utf8;
my ($cat, $slow, $outdir) = @ARGV;
binmode STDOUT, ':encoding(UTF-8)';
open my $s, '<:encoding(UTF-8)', $slow or die; my %slow = map { chomp; $_ => 1 } <$s>; close $s;
open my $c, '<:encoding(UTF-8)', $cat or die;
my @groups = (
  ['Matematică', sub { $_[0] =~ /\b(plus|minus|egal)\b/ }],
  ['Litere', sub { $_[0] =~ /liter|începe cu|silab|alfabet/ }],
  ['Cifre și numere', sub { $_[0] =~ /cifr|număr|numer|câte |numără|numeri/ }],
  ['Culori și forme', sub { $_[0] =~ /culoa|culori|form[aăe]|cerc|pătrat|triunghi|\bstea|inim|romb/ }],
  ['Povestea lui Hupi', sub { $_[0] =~ /hupi|coțofan|cufăr|comoar|prieten/ }],
  ['Cuvinte', sub { my @w = split ' ', $_[0]; @w <= 1 }],
  ['Expresii scurte', sub { my @w = split ' ', $_[0]; @w <= 3 }],
  ['Alte propoziții', sub { 1 }],
);
my %by; my @rows;
while (<$c>) { chomp; next unless length; my ($hash, $text) = split /\t/, $_, 2;
  my $low = lc $text; my $g;
  for (@groups) { if ($_->[1]->($low)) { $g = $_->[0]; last } }
  push @{$by{$g}}, [$hash, $text];
}
close $c;
my $n = 0; my @order;
for my $g (map { $_->[0] } @groups) {
  next unless $by{$g};
  for my $r (sort { lc($a->[1]) cmp lc($b->[1]) } @{$by{$g}}) {
    $n++; my $id = sprintf('R%04d', $n);
    # Emoji can't be read aloud: show the words only (the file name keeps the original text's hash).
    (my $say = $r->[1]) =~ s/[\x{1F000}-\x{1FFFF}\x{2600}-\x{27BF}\x{FE0F}\x{200D}\x{2B00}-\x{2BFF}]//g; $say =~ s/^\s+|\s+$//g;
    push @order, [$id, $g, $say, ($slow{$r->[1]} ? 'încet' : ''), "$r->[0].mp3"];
  }
}
sub esc { my $t = shift; $t =~ s/&/&amp;/g; $t =~ s/</&lt;/g; $t =~ s/>/&gt;/g; $t }
sub csvq { my $t = shift; $t =~ s/"/""/g; qq("$t") }
open my $csv, '>:encoding(UTF-8)', "$outdir/hupi-voce-ro.csv" or die;
print $csv "\x{FEFF}Nr,Grup,Text,Ritm,Fișier\r\n";
print $csv join(',', map { csvq($_) } @$_), "\r\n" for @order;
close $csv;
my %count; $count{$_->[1]}++ for @order;
open my $h, '>:encoding(UTF-8)', "$outdir/hupi-voce-ro.html" or die;
print $h <<"HTML";
<!DOCTYPE html><html lang="ro"><head><meta charset="utf-8"><title>Vocea lui Hupi: scenariu de înregistrare (română)</title>
<style>
body{font-family:Segoe UI,Arial,sans-serif;margin:32px;color:#2b2118;max-width:960px}
h1{font-size:26px;margin:0 0 4px}h2{font-size:20px;margin:32px 0 8px;page-break-after:avoid}
.note{background:#fff7e6;border:1px solid #f0d9a8;border-radius:10px;padding:12px 18px;margin:16px 0;line-height:1.5}
table{border-collapse:collapse;width:100%}td,th{border-bottom:1px solid #e6ddd0;padding:6px 8px;text-align:left;vertical-align:top}
th{background:#f6efe4;font-size:13px}td.nr{font-family:Consolas,monospace;color:#7a6a58;white-space:nowrap;width:70px}
td.t{font-size:18px}td.r{color:#b5541c;font-size:13px;width:50px}td.f{font-family:Consolas,monospace;font-size:11px;color:#9a8a78;width:150px}
td.ok{width:28px}td.ok span{display:inline-block;width:16px;height:16px;border:1.5px solid #9a8a78;border-radius:3px}
tr{page-break-inside:avoid}
</style></head><body>
<h1>Vocea lui Hupi: scenariu de înregistrare (română)</h1>
<div>@{[scalar @order]} de rânduri, din <code>tools/voice/catalog-ro.tsv</code> (10 decembrie 2026)</div>
<div class="note">
<b>Cum se înregistrează</b><br>
• O înregistrare pentru fiecare rând. Salvează fișierul cu numărul rândului: <b>R0001.wav</b>, R0002.wav… (sau .mp3).<br>
• Citește exact textul scris, cu tonul dat de punctuație: „!” vesel, „?” ca o întrebare.<br>
• Rândurile marcate <b>încet</b> se citesc puțin mai rar.<br>
• Literele sunt scrise cum se pronunță („be”, „ce”, „ics”). Numerele scrise cu cifre se citesc firesc, în cuvinte: „Ai 12 abțibilduri.” se citește „Ai doisprezece abțibilduri.”; parantezele se citesc și ele: „(până la 10)” devine „până la zece”.<br>
• Numele copilului nu se înregistrează: frazele sunt fără nume.<br>
• Cameră liniștită, același microfon și aceeași distanță tot timpul. Mono, 44,1 sau 48 kHz. Liniștea de la capete se taie automat.<br>
• Coloana <i>Fișier</i> e numele pe care îl caută aplicația; nu trebuie folosit la înregistrare.
</div>
<div class="note"><b>Grupuri</b><br>
HTML
print $h join('<br>', map { esc($_) . ": $count{$_}" } grep { $count{$_} } map { $_->[0] } @groups), "</div>\n";
my $cur = '';
for my $r (@order) {
  if ($r->[1] ne $cur) {
    print $h "</table>\n" if $cur; $cur = $r->[1];
    print $h "<h2>", esc($cur), " ($count{$cur})</h2>\n<table><tr><th>Nr</th><th>Text</th><th>Ritm</th><th>Fișier</th><th>✓</th></tr>\n";
  }
  printf $h qq(<tr><td class="nr">%s</td><td class="t">%s</td><td class="r">%s</td><td class="f">%s</td><td class="ok"><span></span></td></tr>\n), map { esc($_) } @$r[0,2,3,4];
}
print $h "</table>\n</body></html>\n"; close $h;
print "rows: ", scalar(@order), "\n"; print "$_: $count{$_}\n" for grep { $count{$_} } map { $_->[0] } @groups;
