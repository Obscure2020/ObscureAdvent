#lang racket
(require math/matrix)

; I got seriously stuck on Day 7, because while I could write a program to recursively
; work out the answer to Part 1, I was completely banging my head against the wall on
; Part 2, oblivious to the idea that it could be represented as a system of linear
; equations. Now while I did not look at anyone else's code to develop this final
; version, full credit for the strategy of this solution goes to DeadlyRedCube
; on Reddit.
;
; https://www.reddit.com/r/adventofcode/comments/1yeuk5m/2026_day_7_solutions/19tr7opv7snlw/

(define (readfile)
  (define line (read-line))
  (if (eof-object? line) '()
    (let ([trimmed (string-trim line)])
      (if (non-empty-string? trimmed) (cons trimmed (readfile)) (readfile))
    )
  )
)

(define (extract-node-names line)
  (define extract-1 (regexp-match #px"^([a-zA-Z]+) is at (\\d+),(\\d+)$" line))
  (define extract-2 (regexp-match #px"^([a-zA-Z]+) is ([+-]*)(\\d+),([+-]*)(\\d+) from ([a-zA-Z]+)$" line))
  (define extract-3 (regexp-match #px"^([a-zA-Z]+) is between ([a-zA-Z]+) and ([a-zA-Z]+)$" line))
  (cond
    [extract-1 (list (list-ref extract-1 1))]
    [extract-2 (list (list-ref extract-2 1) (list-ref extract-2 6))]
    [extract-3 (cdr extract-3)]
    [else (error "Unrecognized line pattern.")]
  )
)

(define lines (with-input-from-file "input.txt" readfile #:mode 'text))
(define node-names (flatten (list "SHOVEL" "X" (remove* (list "SHOVEL" "X") (sort (remove-duplicates (flatten (map extract-node-names lines))) string<?)))))
(define num-rows (length lines))
(define num-cols (+ (length node-names) 2))
(define pre-matrix (make-vector (* num-rows num-cols) 0))

(define (fill-matrix-loop lines-remaining index)
  (cond
    [(empty? lines-remaining) (void)]
    [else
      (define extract-1 (regexp-match #px"^([a-zA-Z]+) is at (\\d+),(\\d+)$" (car lines-remaining)))
      (define extract-2 (regexp-match #px"^([a-zA-Z]+) is ([+-]*)(\\d+),([+-]*)(\\d+) from ([a-zA-Z]+)$" (car lines-remaining)))
      (define extract-3 (regexp-match #px"^([a-zA-Z]+) is between ([a-zA-Z]+) and ([a-zA-Z]+)$" (car lines-remaining)))
      (cond
        [extract-1
          (define row index)
          (define col (index-of node-names (list-ref extract-1 1)))
          (vector-set! pre-matrix (+ (* row num-cols) col) 1)
          (set! col (- num-cols 2))
          (vector-set! pre-matrix (+ (* row num-cols) col) (string->number (list-ref extract-1 2)))
          (set! col (- num-cols 1))
          (vector-set! pre-matrix (+ (* row num-cols) col) (string->number (list-ref extract-1 3)))
        ]
        [extract-2
          (define row index)
          (define col (index-of node-names (list-ref extract-2 1)))
          (vector-set! pre-matrix (+ (* row num-cols) col) 1)
          (set! col (index-of node-names (list-ref extract-2 6)))
          (vector-set! pre-matrix (+ (* row num-cols) col) -1)
          (set! col (- num-cols 2))
          (vector-set! pre-matrix (+ (* row num-cols) col) (* (string->number (list-ref extract-2 3)) (if (string=? (list-ref extract-2 2) "-") -1 1)))
          (set! col (- num-cols 1))
          (vector-set! pre-matrix (+ (* row num-cols) col) (* (string->number (list-ref extract-2 5)) (if (string=? (list-ref extract-2 4) "-") -1 1)))
        ]
        [extract-3
          (define row index)
          (define col (index-of node-names (list-ref extract-3 1)))
          (vector-set! pre-matrix (+ (* row num-cols) col) 2)
          (set! col (index-of node-names (list-ref extract-3 2)))
          (vector-set! pre-matrix (+ (* row num-cols) col) -1)
          (set! col (index-of node-names (list-ref extract-3 3)))
          (vector-set! pre-matrix (+ (* row num-cols) col) -1)
        ]
        [else (error "Unrecognized line pattern.")]
      )
      (fill-matrix-loop (cdr lines-remaining) (+ index 1))
    ]
  )
)

(fill-matrix-loop lines 0)
(define result (matrix-row-echelon (vector->matrix num-rows num-cols pre-matrix) #t #t))

(define (extract-node-result name current-row)
  (define expected-col (index-of node-names name))
  (cond
    [(>= current-row num-rows) (string-append "No value for node \"" name "\" found in result.")]
    [(= (matrix-ref result current-row expected-col) 1) (string-append (number->string (matrix-ref result current-row (- num-cols 2))) "," (number->string (matrix-ref result current-row (- num-cols 1))))]
    [else (extract-node-result name (+ current-row 1))]
  )
)

(display "Part #1 - ")
(display (extract-node-result "SHOVEL" 0))
(newline)
(display "Part #2 - ")
(display (extract-node-result "X" 0))
(newline)