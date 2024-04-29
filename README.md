# PRIORITY QUEUE CODING ASSIGNMENT

## Description
The idea is to create 4 queues and keep insertion order, so
there will be the most recent messages on the top. 

1. enqueue
   * We keep insert time and do not recalculate total order
   * Implicitly accepts the current time
2. dequeue
   * Our graphs are monotonically growing, so we can pull the orders from the top 
   * Accepts the current time
(tails of our queues) and calculate the max priority.  
3. getPosition
   * Requires reconstruction of the whole BST, then we use ```HashMap.headSet``` 
   * Accepts the current time
4. remove
   * Removes are fast as we use HashMap
5. getIdListSortedByPriority
   * Requires reconstruction of the whole queue
   * Accepts the current time
6. getAverageWaitTime
   * We collect sum of insertion times in the queue on ```enqueue```, ```dequeue```,
   * Accepts the current time
```remove``` and then calculate the avr time based on current time

![img.png](img.png)

## References

https://docs.google.com/document/d/1WsbwFhsbctyUN5M25nCZsT-OQrN_CIgToZNbO2enEtA/edit

https://en.wikipedia.org/wiki/Kinetic_heap

https://github.com/frankfarrell/kds4j

https://github.com/btrekkie/RedBlackNode

https://ics.uci.edu/~eppstein/261/s21w7.pdf

https://tildesites.bowdoin.edu/~ltoma/teaching/cs231/fall11/Lectures/10-augmentedTrees/augtrees.pdf

https://iq.opengenus.org/kinetic-heap/

https://www.cs.princeton.edu/courses/archive/fall03/cs528/handouts/faster%20kinetic%20heaps.pdf

https://www.desmos.com/calculator/itvexxgcv7

