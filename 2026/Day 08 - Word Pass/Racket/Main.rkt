#lang racket

(define (normalize-newlines-unicode input)
  (define prev-work input)
  (define work input)
  (let loop () (set! work (string-replace work "\r\n" "\n")) (unless (string=? prev-work work) (set! prev-work work) (loop)))
  (set! work (string-replace work "\x0b" "\n"))
  (set! work (string-replace work "\f" "\n"))
  (set! work (string-replace work "\r" "\n"))
  (set! work (string-replace work "\x85" "\n"))
  (set! work (string-replace work "\u2028" "\n"))
  (set! work (string-replace work "\u2029" "\n"))
  work
)

(define (get-extended-char seed index)
  (define len (string-length seed))
  (cond
    [(< index len) (string-ref seed index)]
    [else
      (define chunk-size 1)
      (let loop () (when (<= len index) (set! len (+ len chunk-size)) (set! chunk-size (add1 chunk-size)) (loop)))
      (get-extended-char seed (+ (- chunk-size 2) (- len index 1)))
    ]
  )
)

(define regex-chunks (regexp-match #px"Seed: (.+)\nPassword start: (\\d+)\nPassword length: (\\d+)" (normalize-newlines-unicode (file->string "input.txt"))))
(unless regex-chunks (error "Regex pattern could not match against input file."))
(define seed (list-ref regex-chunks 1))
(define start (sub1 (string->number (list-ref regex-chunks 2))))
(define len (string->number (list-ref regex-chunks 3)))

(display "Part #1 - ")
(for-each (compose1 display (curry get-extended-char seed)) (range start (+ start len)))
(newline)
(set! start (+ start 100000000000000))
(display "Part #2 - ")
(for-each (compose1 display (curry get-extended-char seed)) (range start (+ start len)))
(newline)