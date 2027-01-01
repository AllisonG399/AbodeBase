// Window light and soft plant shadows on a sand wall: the site's main
// motif (AGENTS.md), drawn for AbodeBase. It keeps its own colors, as the
// logo does. Decorative only, so screen readers skip it.
export function WallLight({ className }: { className?: string }) {
  return (
    <svg
      viewBox="0 0 1440 680"
      preserveAspectRatio="xMidYMid slice"
      aria-hidden="true"
      focusable="false"
      className={className}
    >
      <defs>
        <linearGradient id="wall-wl" x2="1" y2="1">
          <stop stopColor="#efe2cd" />
          <stop offset=".55" stopColor="#e6d3b7" />
          <stop offset="1" stopColor="#d9c09d" />
        </linearGradient>
        <filter id="wall-b1" x="-10%" y="-10%" width="120%" height="120%">
          <feGaussianBlur stdDeviation="4.5" />
        </filter>
        <filter id="wall-b2">
          <feGaussianBlur stdDeviation="3" />
        </filter>
      </defs>
      <path fill="url(#wall-wl)" d="M0 0h1440v680H0z" />
      <g filter="url(#wall-b2)" fill="#fff6e4" opacity=".62">
        <path d="M610-20h210L690 300H480zM850-20h210L930 300H720zM1090-20h210l-130 320H960zM470 326h210L550 640H340zM710 326h210L790 640H580zM950 326h210l-130 314H820z" />
      </g>
      <g filter="url(#wall-b1)" opacity=".17">
        <path
          d="M1130 -90Q980 60 800 270"
          stroke="#5d452c"
          strokeWidth="3.4"
          fill="none"
          strokeLinecap="round"
        />
        <path fill="#5d452c" d="M1069 -28Q1052 40 1091 123Q1105 32 1069 -28z" />
        <path fill="#5d452c" d="M1069 -28Q1008 -61 917 -44Q1002 -8 1069 -28z" />
        <path fill="#5d452c" d="M1037 5Q1018 77 1055 169Q1072 71 1037 5z" />
        <path fill="#5d452c" d="M1037 5Q970 -25 873 -3Q967 29 1037 5z" />
        <path fill="#5d452c" d="M1005 40Q983 116 1017 217Q1037 112 1005 40z" />
        <path fill="#5d452c" d="M1005 40Q931 13 828 41Q931 67 1005 40z" />
        <path fill="#5d452c" d="M972 75Q948 155 978 265Q1002 154 972 75z" />
        <path fill="#5d452c" d="M972 75Q891 53 783 87Q895 107 972 75z" />
        <path fill="#5d452c" d="M939 112Q911 182 937 281Q965 183 939 112z" />
        <path fill="#5d452c" d="M939 112Q865 93 771 131Q872 147 939 112z" />
        <path fill="#5d452c" d="M905 149Q875 210 897 297Q929 213 905 149z" />
        <path fill="#5d452c" d="M905 149Q839 134 759 175Q849 187 905 149z" />
        <path fill="#5d452c" d="M871 188Q839 239 858 315Q892 244 871 188z" />
        <path fill="#5d452c" d="M871 188Q813 174 747 217Q825 227 871 188z" />
        <path fill="#5d452c" d="M836 229Q803 269 821 334Q856 277 836 229z" />
        <path fill="#5d452c" d="M836 229Q785 215 734 258Q800 267 836 229z" />
        <path fill="#5d452c" d="M800 270Q767 300 784 354Q820 310 800 270z" />
        <path fill="#5d452c" d="M800 270Q757 256 719 298Q775 307 800 270z" />
        <path
          d="M1330 -60Q1240 200 1080 430"
          stroke="#5d452c"
          strokeWidth="3.4"
          fill="none"
          strokeLinecap="round"
        />
        <path fill="#5d452c" d="M1291 43Q1301 115 1371 182Q1348 88 1291 43z" />
        <path fill="#5d452c" d="M1291 43Q1219 34 1136 85Q1233 86 1291 43z" />
        <path fill="#5d452c" d="M1270 93Q1277 171 1345 250Q1326 147 1270 93z" />
        <path fill="#5d452c" d="M1270 93Q1192 88 1103 142Q1207 140 1270 93z" />
        <path
          fill="#5d452c"
          d="M1247 143Q1250 226 1314 317Q1300 207 1247 143z"
        />
        <path
          fill="#5d452c"
          d="M1247 143Q1164 141 1069 200Q1180 193 1247 143z"
        />
        <path
          fill="#5d452c"
          d="M1222 192Q1221 281 1280 384Q1273 265 1222 192z"
        />
        <path
          fill="#5d452c"
          d="M1222 192Q1134 194 1033 257Q1152 245 1222 192z"
        />
        <path
          fill="#5d452c"
          d="M1197 241Q1187 320 1235 415Q1239 308 1197 241z"
        />
        <path
          fill="#5d452c"
          d="M1197 241Q1117 241 1030 302Q1136 292 1197 241z"
        />
        <path
          fill="#5d452c"
          d="M1170 289Q1152 358 1192 444Q1206 350 1170 289z"
        />
        <path
          fill="#5d452c"
          d="M1170 289Q1099 288 1024 346Q1118 338 1170 289z"
        />
        <path
          fill="#5d452c"
          d="M1141 337Q1118 395 1150 471Q1172 391 1141 337z"
        />
        <path
          fill="#5d452c"
          d="M1141 337Q1079 333 1017 388Q1100 383 1141 337z"
        />
        <path
          fill="#5d452c"
          d="M1111 384Q1084 430 1110 496Q1138 431 1111 384z"
        />
        <path
          fill="#5d452c"
          d="M1111 384Q1057 378 1009 429Q1079 427 1111 384z"
        />
        <path
          fill="#5d452c"
          d="M1080 430Q1050 465 1072 520Q1104 470 1080 430z"
        />
        <path
          fill="#5d452c"
          d="M1080 430Q1034 422 999 468Q1057 471 1080 430z"
        />
        <path
          d="M1500 120Q1370 330 1290 600"
          stroke="#5d452c"
          strokeWidth="3.4"
          fill="none"
          strokeLinecap="round"
        />
        <path
          fill="#5d452c"
          d="M1450 206Q1452 276 1512 345Q1501 254 1450 206z"
        />
        <path
          fill="#5d452c"
          d="M1450 206Q1382 190 1300 231Q1391 243 1450 206z"
        />
        <path
          fill="#5d452c"
          d="M1423 258Q1425 333 1488 412Q1475 312 1423 258z"
        />
        <path
          fill="#5d452c"
          d="M1423 258Q1349 249 1262 299Q1362 302 1423 258z"
        />
        <path
          fill="#5d452c"
          d="M1398 311Q1400 392 1464 480Q1451 372 1398 311z"
        />
        <path
          fill="#5d452c"
          d="M1398 311Q1317 311 1227 371Q1335 362 1398 311z"
        />
        <path
          fill="#5d452c"
          d="M1374 366Q1374 446 1435 536Q1425 428 1374 366z"
        />
        <path
          fill="#5d452c"
          d="M1374 366Q1293 372 1209 440Q1315 422 1374 366z"
        />
        <path
          fill="#5d452c"
          d="M1351 422Q1346 493 1401 571Q1397 476 1351 422z"
        />
        <path
          fill="#5d452c"
          d="M1351 422Q1280 431 1214 499Q1306 478 1351 422z"
        />
        <path
          fill="#5d452c"
          d="M1329 480Q1320 541 1368 607Q1371 525 1329 480z"
        />
        <path
          fill="#5d452c"
          d="M1329 480Q1268 489 1219 554Q1298 533 1329 480z"
        />
        <path
          fill="#5d452c"
          d="M1309 539Q1295 591 1338 645Q1347 576 1309 539z"
        />
        <path
          fill="#5d452c"
          d="M1309 539Q1256 547 1224 608Q1290 589 1309 539z"
        />
        <path
          fill="#5d452c"
          d="M1290 600Q1272 641 1310 683Q1325 629 1290 600z"
        />
        <path
          fill="#5d452c"
          d="M1290 600Q1245 605 1228 659Q1283 644 1290 600z"
        />
        <path
          d="M660 -110Q560 -10 400 60"
          stroke="#5d452c"
          strokeWidth="3.4"
          fill="none"
          strokeLinecap="round"
        />
        <path fill="#5d452c" d="M618 -71Q593 -20 622 49Q646 -22 618 -71z" />
        <path fill="#5d452c" d="M618 -71Q574 -109 500 -98Q562 -56 618 -71z" />
        <path fill="#5d452c" d="M587 -47Q555 7 576 86Q609 11 587 -47z" />
        <path fill="#5d452c" d="M587 -47Q537 -85 456 -74Q526 -32 587 -47z" />
        <path fill="#5d452c" d="M554 -23Q515 32 525 121Q568 43 554 -23z" />
        <path fill="#5d452c" d="M554 -23Q498 -62 410 -52Q488 -9 554 -23z" />
        <path fill="#5d452c" d="M518 -1Q475 44 477 126Q527 61 518 -1z" />
        <path fill="#5d452c" d="M518 -1Q468 -37 387 -25Q458 16 518 -1z" />
        <path fill="#5d452c" d="M481 21Q437 52 435 122Q486 74 481 21z" />
        <path fill="#5d452c" d="M481 21Q439 -14 371 3Q431 40 481 21z" />
        <path fill="#5d452c" d="M442 41Q399 59 396 118Q446 87 442 41z" />
        <path fill="#5d452c" d="M442 41Q408 9 353 28Q401 62 442 41z" />
        <path fill="#5d452c" d="M400 60Q361 67 360 114Q405 99 400 60z" />
        <path fill="#5d452c" d="M400 60Q375 30 333 53Q369 84 400 60z" />
      </g>
    </svg>
  );
}
