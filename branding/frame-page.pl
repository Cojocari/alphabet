#!/usr/bin/perl
# Writes one framed screenshot page from branding/appstore-frame.html, used by frame-appstore.sh and frame-play.sh.
# Usage: perl branding/frame-page.pl <template> <page out> <width> <height> <raw png next to the page> <caption>
# Copies linen.webp next to the page (the template's background).
use strict; use warnings; use File::Copy; use File::Basename;
my ($tpl, $out, $W, $H, $img, $cap) = @ARGV;
open my $f, "<", $img or die "no $img\n"; binmode $f; read $f, my $png, 24;
my ($iw, $ih) = unpack "N2", substr($png, 16, 8);
sub r { int($_[0] + 0.5) }
my $top = r($H * 0.15); my $b = r(($W < $H ? $W : $H) * 0.012);
my ($aw, $ah) = ($W * 0.86, $H - $top - r($H * 0.045));
my $s = $aw / $iw < $ah / $ih ? $aw / $iw : $ah / $ih;
my ($w, $h) = (r($iw * $s), r($ih * $s));
my $chars = () = $cap =~ /[^\x80-\xBF]/g; # characters, not UTF-8 bytes
my $font = $W * ($W < $H * 0.6 ? 0.072 : 0.058) * ($chars > 44 ? 0.85 : 1); # long captions: two lines, not three
$font = $H * 0.056 if $W > $H; # landscape: the caption band is short, size by height
$cap =~ s/&/&amp;/g; $cap =~ s/</&lt;/g;
my %v = (W => $W, H => $H, TOP => $top, CAP_TOP => r($H * 0.02), CAP_H => $top - r($H * 0.035),
         FONT => r($font), FW => $w, FH => $h, BORDER => $b,
         LEFT => r(($W - $w) / 2 - $b), R => r(($W < $H ? $W : $H) * 0.06), IR => r(($W < $H ? $W : $H) * 0.05),
         CAP => $cap, IMG => basename($img));
open my $t, "<", $tpl or die; local $/; my $x = <$t>;
$x =~ s/\{\{(\w+)\}\}/$v{$1}/g;
open my $o, ">", $out or die; print $o $x; close $o;
copy(dirname($tpl) . "/../app/src/commonMain/composeResources/drawable/linen.webp", dirname($out) . "/linen.webp")
  unless -e dirname($out) . "/linen.webp";
